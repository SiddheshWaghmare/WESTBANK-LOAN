
package com.westbank.loan;

import com.westbank.loan.config.LoanConfigProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LoanConfigProperties.class)
public class WestbankLoanApplication {
    public static void main(String[] args) {
        SpringApplication.run(WestbankLoanApplication.class, args);
    }
}
