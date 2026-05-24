package com.westbank.loan.service;

import com.westbank.loan.config.LoanConfigProperties;
import com.westbank.loan.dto.LoanApplicationRequest;
import com.westbank.loan.dto.LoanApplicationResponse;
import com.westbank.loan.entity.*;
import com.westbank.loan.exception.ResourceNotFoundException;
import com.westbank.loan.repository.LoanApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanApplicationService {

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ContractService contractService;

    @Autowired
    private LoanConfigProperties loanConfig;

    public LoanApplicationResponse createLoanApplication(LoanApplicationRequest request) {
        User customer = userService.getCurrentUser();

        LoanApplication loan = new LoanApplication();
        loan.setLoanReason(request.getLoanReason());
        loan.setPropertyType(request.getPropertyType());
        loan.setAddress(request.getAddress());
        loan.setPurchasePrice(request.getPurchasePrice());
        loan.setLoanAmount(request.getLoanAmount());
        loan.setLoanTermMonths(request.getLoanTermMonths());
        loan.setCustomer(customer);
        loan.setCoBorrowerFirstName(request.getCoBorrowerFirstName());
        loan.setCoBorrowerLastName(request.getCoBorrowerLastName());
        loan.setCoBorrowerEmail(request.getCoBorrowerEmail());
        loan.setDataAccessConsent(request.getDataAccessConsent());
        loan.setStatus(LoanStatus.INITIALIZED);

        LoanApplication savedLoan = loanApplicationRepository.save(loan);
        return convertToResponse(savedLoan);
    }

    public List<LoanApplicationResponse> getLoanApplicationsByStatus(LoanStatus status) {
        return loanApplicationRepository.findByStatus(status).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<LoanApplicationResponse> getLoanApplicationsByStatuses(List<LoanStatus> statuses) {
        return loanApplicationRepository.findByStatusIn(statuses).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<LoanApplicationResponse> getCustomerLoanApplications() {
        User customer = userService.getCurrentUser();
        return loanApplicationRepository.findByCustomerId(customer.getId()).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public LoanApplicationResponse getLoanApplicationById(Long id) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));
        return convertToResponse(loan);
    }

    @Transactional
    public LoanApplicationResponse acceptLoanApplication(Long id) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));
        loan.setStatus(LoanStatus.UNDER_CONSIDERATION);
        LoanApplication savedLoan = loanApplicationRepository.save(loan);
        return convertToResponse(savedLoan);
    }

    @Transactional
    public LoanApplicationResponse processLoanApplication(Long id) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        BigDecimal monthlyPayment = calculateMonthlyPayment(
                loan.getLoanAmount(),
                loan.getLoanTermMonths()
        );

        boolean isCreditWorthy = loanConfig.getCredit().getWorthyNames().stream()
                .anyMatch(name -> loan.getCustomer().getFirstName().equalsIgnoreCase(name));
        boolean hasBankPrivilege = loanConfig.getBank().getPrivilegeNames().stream()
                .anyMatch(name -> loan.getCustomer().getLastName().equalsIgnoreCase(name));
        boolean isHighRisk = loanConfig.getRisk().getHighRiskPropertyTypes().stream()
                .anyMatch(type -> loan.getPropertyType().name().equalsIgnoreCase(type));

        if (isHighRisk) {
            loan.setStatus(LoanStatus.WORTHINESS_ANALYSIS);
        } else {
            loan.setStatus(LoanStatus.APPROVED);
            loan.setApprovalDeadline(LocalDate.now().plusDays(loanConfig.getApproval().getDeadlineDays()));
            contractService.createContract(loan, monthlyPayment);
        }

        LoanApplication savedLoan = loanApplicationRepository.save(loan);
        return convertToResponse(savedLoan);
    }

    @Transactional
    public LoanApplicationResponse managerDecision(Long id, boolean approve) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (approve) {
            BigDecimal monthlyPayment = calculateMonthlyPayment(
                    loan.getLoanAmount(),
                    loan.getLoanTermMonths()
            );
            loan.setStatus(LoanStatus.APPROVED);
            loan.setApprovalDeadline(LocalDate.now().plusDays(loanConfig.getApproval().getDeadlineDays()));
            contractService.createContract(loan, monthlyPayment);
        } else {
            loan.setStatus(LoanStatus.REJECTED);
        }

        LoanApplication savedLoan = loanApplicationRepository.save(loan);
        return convertToResponse(savedLoan);
    }

    @Transactional
    public LoanApplicationResponse customerSignContract(Long id, boolean sign) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (sign) {
            contractService.customerSign(id);
            loan.setStatus(LoanStatus.ACCEPTED);
        } else {
            loan.setStatus(LoanStatus.CANCELED);
        }

        LoanApplication savedLoan = loanApplicationRepository.save(loan);
        return convertToResponse(savedLoan);
    }

    @Transactional
    public LoanApplicationResponse managerSignContract(Long id) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        contractService.managerSign(id);
        loan.setStatus(LoanStatus.SETTLED);

        LoanApplication savedLoan = loanApplicationRepository.save(loan);
        return convertToResponse(savedLoan);
    }

    private BigDecimal calculateMonthlyPayment(BigDecimal loanAmount, int termMonths) {
        BigDecimal annualRate = loanConfig.getInterest().getAnnualRate();
        BigDecimal monthlyRate = annualRate.divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = monthlyRate.add(BigDecimal.ONE);
        BigDecimal power = onePlusRate.pow(termMonths);
        
        BigDecimal numerator = loanAmount.multiply(monthlyRate).multiply(power);
        BigDecimal denominator = power.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private LoanApplicationResponse convertToResponse(LoanApplication loan) {
        LoanApplicationResponse response = new LoanApplicationResponse();
        response.setId(loan.getId());
        response.setLoanReason(loan.getLoanReason());
        response.setPropertyType(loan.getPropertyType());
        response.setAddress(loan.getAddress());
        response.setPurchasePrice(loan.getPurchasePrice());
        response.setLoanAmount(loan.getLoanAmount());
        response.setLoanTermMonths(loan.getLoanTermMonths());
        response.setStatus(loan.getStatus());
        response.setCreatedAt(loan.getCreatedAt());
        response.setUpdatedAt(loan.getUpdatedAt());
        return response;
    }
}
