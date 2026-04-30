package TaxMe.demo.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class DashboardDto {
    private BigDecimal totalUnpaid;
    private BigDecimal totalPaidThisYear;
    private LocalDate nextDeadline;
    private String nextDeadlineDescription;
    private long overdueCount;
    private long dueThisMonthCount;
    private long pendingReminders;
}
