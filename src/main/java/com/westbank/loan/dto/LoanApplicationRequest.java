
package com.westbank.loan.dto;

import com.westbank.loan.entity.PropertyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationRequest {
    
    @NotBlank(message = "Loan reason is required")
    private String loanReason;
    
    @NotNull(message = "Property type is required")
    private PropertyType propertyType;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    @NotNull(message = "Purchase price is required")
    @DecimalMin(value = "0.01", message = "Purchase price must be positive")
    private BigDecimal purchasePrice;
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "0.01", message = "Loan amount must be positive")
    private BigDecimal loanAmount;
    
    @NotNull(message = "Loan term is required")
    @Positive(message = "Loan term must be positive")
    private Integer loanTermMonths;
    
    private String coBorrowerFirstName;
    private String coBorrowerLastName;
    private String coBorrowerEmail;
    
    @NotNull(message = "Data access consent is required")
    private Boolean dataAccessConsent;
}
