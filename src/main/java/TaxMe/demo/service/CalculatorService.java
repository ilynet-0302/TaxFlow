package TaxMe.demo.service;

import TaxMe.demo.dto.CalculationRequest;
import TaxMe.demo.dto.CalculationResult;
import TaxMe.demo.model.TaxRule;
import TaxMe.demo.model.enums.ObligationType;
import TaxMe.demo.model.enums.UserType;
import TaxMe.demo.repository.TaxRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalculatorService {

    private final TaxRuleRepository taxRuleRepository;

    public CalculationResult calculate(CalculationRequest request) {
        BigDecimal grossIncome = request.getIncomeAmount();
        UserType userType = request.getUserType();
        ObligationType obligationType = request.getObligationType();

        List<CalculationResult.BreakdownItem> breakdown = new ArrayList<>();

        // Step 1: Determine recognized expenses (25% for freelancers/self-employed)
        BigDecimal expenseRate = getExpenseRate(userType);
        BigDecimal recognizedExpenses = grossIncome.multiply(expenseRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxableIncome = grossIncome.subtract(recognizedExpenses);

        breakdown.add(CalculationResult.BreakdownItem.builder()
                .label("Gross Income")
                .amount(grossIncome)
                .description("Total income before deductions")
                .build());

        if (recognizedExpenses.compareTo(BigDecimal.ZERO) > 0) {
            breakdown.add(CalculationResult.BreakdownItem.builder()
                    .label("Recognized Expenses (" + expenseRate.multiply(BigDecimal.valueOf(100)).intValue() + "%)")
                    .amount(recognizedExpenses.negate())
                    .description("Standardized expense deduction")
                    .build());
        }

        breakdown.add(CalculationResult.BreakdownItem.builder()
                .label("Taxable Income")
                .amount(taxableIncome)
                .description("Income after expense deduction")
                .build());

        // Step 2: Calculate tax based on rules
        BigDecimal estimatedTax = BigDecimal.ZERO;
        BigDecimal socialSecurity = BigDecimal.ZERO;
        BigDecimal healthInsurance = BigDecimal.ZERO;

        List<TaxRule> activeRules = taxRuleRepository.findActiveRules(LocalDate.now());

        for (TaxRule rule : activeRules) {
            if (!rule.getEnabled()) continue;

            // Check if rule applies to this user type
            if (rule.getUserType() != null && rule.getUserType() != userType) continue;

            BigDecimal ruleAmount = BigDecimal.ZERO;

            if (rule.getRate() != null) {
                BigDecimal rate = rule.getRate().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                ruleAmount = taxableIncome.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            } else if (rule.getFixedAmount() != null) {
                ruleAmount = rule.getFixedAmount();
            }

            switch (rule.getObligationType()) {
                case INCOME_TAX:
                    if (obligationType == ObligationType.INCOME_TAX || obligationType == rule.getObligationType()) {
                        estimatedTax = estimatedTax.add(ruleAmount);
                        breakdown.add(CalculationResult.BreakdownItem.builder()
                                .label(rule.getName())
                                .amount(ruleAmount)
                                .description(rule.getDescription())
                                .build());
                    }
                    break;
                case SOCIAL_SECURITY:
                    socialSecurity = socialSecurity.add(ruleAmount);
                    breakdown.add(CalculationResult.BreakdownItem.builder()
                            .label(rule.getName())
                            .amount(ruleAmount)
                            .description(rule.getDescription())
                            .build());
                    break;
                case HEALTH_INSURANCE:
                    healthInsurance = healthInsurance.add(ruleAmount);
                    breakdown.add(CalculationResult.BreakdownItem.builder()
                            .label(rule.getName())
                            .amount(ruleAmount)
                            .description(rule.getDescription())
                            .build());
                    break;
                default:
                    if (rule.getObligationType() == obligationType) {
                        estimatedTax = estimatedTax.add(ruleAmount);
                        breakdown.add(CalculationResult.BreakdownItem.builder()
                                .label(rule.getName())
                                .amount(ruleAmount)
                                .description(rule.getDescription())
                                .build());
                    }
                    break;
            }
        }

        BigDecimal totalObligation = estimatedTax.add(socialSecurity).add(healthInsurance);

        breakdown.add(CalculationResult.BreakdownItem.builder()
                .label("Total Estimated Obligation")
                .amount(totalObligation)
                .description("Sum of all applicable taxes and contributions")
                .build());

        return CalculationResult.builder()
                .grossIncome(grossIncome)
                .recognizedExpenses(recognizedExpenses)
                .taxableIncome(taxableIncome)
                .estimatedTax(estimatedTax)
                .socialSecurity(socialSecurity)
                .healthInsurance(healthInsurance)
                .totalObligation(totalObligation)
                .obligationType(obligationType.name())
                .userType(userType.name())
                .breakdown(breakdown)
                .build();
    }

    private BigDecimal getExpenseRate(UserType userType) {
        return switch (userType) {
            case FREELANCER, SELF_EMPLOYED -> BigDecimal.valueOf(0.25);
            default -> BigDecimal.ZERO;
        };
    }
}
