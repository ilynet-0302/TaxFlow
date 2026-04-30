package TaxMe.demo.service;

import TaxMe.demo.dto.DashboardDto;
import TaxMe.demo.model.Obligation;
import TaxMe.demo.model.enums.ObligationStatus;
import TaxMe.demo.repository.ObligationRepository;
import TaxMe.demo.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ObligationRepository obligationRepository;
    private final ReminderRepository reminderRepository;

    public DashboardDto getDashboard(Long userId) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        LocalDate monthEnd = now.withDayOfMonth(now.lengthOfMonth());

        BigDecimal totalUnpaid = obligationRepository.sumUnpaidAmountByUserId(userId);
        BigDecimal totalPaid = obligationRepository.sumPaidAmountByUserIdAndYear(userId, now.getYear());
        long overdueCount = obligationRepository.countByUserIdAndStatus(userId, ObligationStatus.OVERDUE);

        List<Obligation> unpaid = obligationRepository.findUnpaidByUserId(userId);
        LocalDate nextDeadline = unpaid.isEmpty() ? null : unpaid.get(0).getDueDate();
        String nextDesc = unpaid.isEmpty() ? null : unpaid.get(0).getDescription();

        List<Obligation> dueThisMonth = obligationRepository.findByUserIdAndDueDateBetween(userId, monthStart, monthEnd);
        long dueThisMonthCount = dueThisMonth.stream().filter(o -> o.getStatus() != ObligationStatus.PAID).count();

        return DashboardDto.builder()
                .totalUnpaid(totalUnpaid != null ? totalUnpaid : BigDecimal.ZERO)
                .totalPaidThisYear(totalPaid != null ? totalPaid : BigDecimal.ZERO)
                .nextDeadline(nextDeadline)
                .nextDeadlineDescription(nextDesc)
                .overdueCount(overdueCount)
                .dueThisMonthCount(dueThisMonthCount)
                .pendingReminders(0)
                .build();
    }
}
