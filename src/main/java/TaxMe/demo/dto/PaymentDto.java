package TaxMe.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PaymentDto {
    private Long id;

    @NotNull(message = "Obligation ID is required")
    private Long obligationId;

    @NotNull(message = "Paid amount is required")
    @Positive(message = "Paid amount must be positive")
    private BigDecimal paidAmount;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    private String note;
    private String proofFilePath;

    // Read-only fields populated from obligation
    private String obligationDescription;
    private String obligationType;
    private LocalDate createdAt;
}
