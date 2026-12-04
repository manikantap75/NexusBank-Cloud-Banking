package com.nexusbank.account.service;

import com.nexusbank.account.dto.AccountDtos.LoanApplyRequest;
import com.nexusbank.account.entity.LoanEntity;
import com.nexusbank.account.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;

    @Transactional
    public LoanEntity applyLoan(Long customerId, LoanApplyRequest req) {
        BigDecimal emi = computeMonthlyEmi(req.getPrincipalAmount(), req.getInterestRate(), req.getTenureMonths());
        return loanRepository.save(LoanEntity.builder()
                .customerId(customerId)
                .loanType(req.getLoanType())
                .principalAmount(req.getPrincipalAmount())
                .interestRate(req.getInterestRate())
                .tenureMonths(req.getTenureMonths())
                .monthlyEmi(emi)
                .status("PENDING")
                .build());
    }

    public List<LoanEntity> getCustomerLoans(Long customerId) {
        return loanRepository.findByCustomerIdOrderByAppliedAtDesc(customerId);
    }

    public List<LoanEntity> getAllLoans() {
        return loanRepository.findAllByOrderByAppliedAtDesc();
    }

    @Transactional
    public LoanEntity updateLoanStatus(Long loanId, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status) && !"PENDING".equals(status)) {
            throw new IllegalArgumentException("Loan status must be APPROVED, REJECTED, or PENDING");
        }
        LoanEntity loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));
        loan.setStatus(status);
        return loanRepository.save(loan);
    }

    public BigDecimal computeMonthlyEmi(BigDecimal principal, BigDecimal annualRate, int months) {
        double p = principal.doubleValue();
        double r = (annualRate.doubleValue() / 12.0) / 100.0;
        double factor = Math.pow(1.0 + r, months);
        double emi = (p * r * factor) / (factor - 1.0);
        return BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
    }
}
