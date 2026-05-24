package com.westbank.loan.controller;

import com.westbank.loan.dto.LoanApplicationResponse;
import com.westbank.loan.entity.LoanStatus;
import com.westbank.loan.service.LoanApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager")
public class ManagerController {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @GetMapping("/loans")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<LoanApplicationResponse>> getWorthinessAnalysisLoans() {
        List<LoanApplicationResponse> responses = 
                loanApplicationService.getLoanApplicationsByStatus(LoanStatus.WORTHINESS_ANALYSIS);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/accepted-loans")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<LoanApplicationResponse>> getAcceptedLoans() {
        List<LoanApplicationResponse> responses = 
                loanApplicationService.getLoanApplicationsByStatus(LoanStatus.ACCEPTED);
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/loans/{id}/decision")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LoanApplicationResponse> makeDecision(
            @PathVariable Long id,
            @RequestParam boolean approve) {
        LoanApplicationResponse response = loanApplicationService.managerDecision(id, approve);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/loans/{id}/sign")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LoanApplicationResponse> signContract(@PathVariable Long id) {
        LoanApplicationResponse response = loanApplicationService.managerSignContract(id);
        return ResponseEntity.ok(response);
    }
}
