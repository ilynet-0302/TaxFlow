package TaxMe.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResult {
    private BigDecimal grossIncome;
    private BigDecimal recognizedExpenses;
    private BigDecimal taxableIncome;
    private BigDecimal estimatedTax;
    private BigDecimal socialSecurity;
    private BigDecimal healthInsurance;
    private BigDecimal totalObligation;
    private String obligationType;
    private String userType;
    private List<BreakdownItem> breakdown;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreakdownItem {
        private String label;
        private BigDecimal amount;
        private String description;
    }
}
