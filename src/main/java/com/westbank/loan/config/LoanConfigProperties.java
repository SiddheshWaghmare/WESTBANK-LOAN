package com.westbank.loan.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ConfigurationProperties(prefix = "loan")
public class LoanConfigProperties {

    private Interest interest = new Interest();
    private Approval approval = new Approval();
    private Risk risk = new Risk();
    private Credit credit = new Credit();
    private Bank bank = new Bank();

    public Interest getInterest() {
        return interest;
    }

    public void setInterest(Interest interest) {
        this.interest = interest;
    }

    public Approval getApproval() {
        return approval;
    }

    public void setApproval(Approval approval) {
        this.approval = approval;
    }

    public Risk getRisk() {
        return risk;
    }

    public void setRisk(Risk risk) {
        this.risk = risk;
    }

    public Credit getCredit() {
        return credit;
    }

    public void setCredit(Credit credit) {
        this.credit = credit;
    }

    public Bank getBank() {
        return bank;
    }

    public void setBank(Bank bank) {
        this.bank = bank;
    }

    public static class Interest {
        private BigDecimal annualRate;

        public BigDecimal getAnnualRate() {
            return annualRate;
        }

        public void setAnnualRate(BigDecimal annualRate) {
            this.annualRate = annualRate;
        }
    }

    public static class Approval {
        private Integer deadlineDays;

        public Integer getDeadlineDays() {
            return deadlineDays;
        }

        public void setDeadlineDays(Integer deadlineDays) {
            this.deadlineDays = deadlineDays;
        }
    }

    public static class Risk {
        private String highRiskPropertyTypes;

        public List<String> getHighRiskPropertyTypes() {
            return Arrays.stream(highRiskPropertyTypes.split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        public void setHighRiskPropertyTypes(String highRiskPropertyTypes) {
            this.highRiskPropertyTypes = highRiskPropertyTypes;
        }
    }

    public static class Credit {
        private String worthyNames;

        public List<String> getWorthyNames() {
            return Arrays.stream(worthyNames.split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        public void setWorthyNames(String worthyNames) {
            this.worthyNames = worthyNames;
        }
    }

    public static class Bank {
        private String privilegeNames;

        public List<String> getPrivilegeNames() {
            return Arrays.stream(privilegeNames.split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        public void setPrivilegeNames(String privilegeNames) {
            this.privilegeNames = privilegeNames;
        }
    }
}
