package TaxMe.demo.dto;

import TaxMe.demo.model.enums.UserType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserProfileDto {
    private Long id;
    private UserType userType;
    private BigDecimal monthlyIncomeEstimate;
    private BigDecimal yearlyIncomeEstimate;
    private Boolean hasProperty;
    private Boolean hasVehicle;
    private Boolean selfEmployed;
    private Boolean remindersEnabled;
    private String preferredReminderMethod;
}
