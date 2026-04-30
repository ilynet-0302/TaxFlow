package TaxMe.demo.dto;

import TaxMe.demo.model.enums.ObligationType;
import TaxMe.demo.model.enums.RecurrenceType;
import TaxMe.demo.model.enums.UserType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TaxRuleDto {
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Obligation type is required")
    private ObligationType obligationType;

    private UserType userType;
    private BigDecimal rate;
    private BigDecimal fixedAmount;
    private Integer dueDay;
    private Integer dueMonth;
    private RecurrenceType recurrenceType;
    private LocalDate activeFrom;
    private LocalDate activeTo;
    private String sourceUrl;
    private String description;
    private Boolean enabled;
}
