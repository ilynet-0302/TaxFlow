package TaxMe.demo.dto;

import TaxMe.demo.model.enums.ObligationType;
import TaxMe.demo.model.enums.UserType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CalculationRequest {
    @NotNull(message = "Income amount is required")
    @Positive(message = "Income must be positive")
    private BigDecimal incomeAmount;

    @NotNull(message = "User type is required")
    private UserType userType;

    @NotNull(message = "Obligation type is required")
    private ObligationType obligationType;
}
