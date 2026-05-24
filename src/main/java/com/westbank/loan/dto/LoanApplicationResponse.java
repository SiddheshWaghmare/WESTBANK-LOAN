
package com.westbank.loan.dto;

import com.westbank.loan.entity.LoanStatus;
import com.westbank.loan.entity.PropertyType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationResponse {
    private Long id;
    private String loanReason;
    private PropertyType propertyType;
    private String address;
    private BigDecimal purchasePrice;
    private BigDecimal loanAmount;
    private Integer loanTermMonths;
    private LoanStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
