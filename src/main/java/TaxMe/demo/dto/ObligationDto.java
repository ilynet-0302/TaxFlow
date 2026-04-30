package TaxMe.demo.dto;

import TaxMe.demo.model.enums.ObligationStatus;
import TaxMe.demo.model.enums.ObligationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ObligationDto {
    private Long id;

    private Long taxRuleId;

    @NotNull(message = "Obligation type is required")
    private ObligationType obligationType;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private ObligationStatus status;

    private String description;

    private String notes;

    private String taxRuleName;

    private LocalDate createdAt;
}
