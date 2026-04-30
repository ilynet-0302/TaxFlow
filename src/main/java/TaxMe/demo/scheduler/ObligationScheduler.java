package TaxMe.demo.scheduler;

import TaxMe.demo.model.Obligation;
import TaxMe.demo.model.Reminder;
import TaxMe.demo.model.enums.ObligationStatus;
import TaxMe.demo.model.enums.ReminderStatus;
import TaxMe.demo.model.enums.ReminderType;
import TaxMe.demo.repository.ObligationRepository;
import TaxMe.demo.repository.ReminderRepository;
import TaxMe.demo.service.NotificationService;
import TaxMe.demo.service.ObligationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ObligationScheduler {

    private final ObligationService obligationService;
    private final ObligationRepository obligationRepository;
    private final ReminderRepository reminderRepository;
    private final NotificationService notificationService;

    /** Runs daily at 6:00 AM to mark overdue obligations */
    @Scheduled(cron = "0 0 6 * * *")
    public void markOverdueObligations() {
        log.info("Running overdue obligation check...");
        obligationService.markOverdueObligations();
        log.info("Overdue obligation check completed.");
    }

    /** Runs daily at 7:00 AM to generate reminders */
    @Scheduled(cron = "0 0 7 * * *")
    public void generateReminders() {
        log.info("Running reminder generation...");
        LocalDate today = LocalDate.now();

        List<Obligation> unpaidObligations = obligationRepository.findOverdueObligations(
                today.plusYears(1)); // Get all non-paid, non-cancelled

        for (Obligation obligation : unpaidObligations) {
            long daysUntilDue = ChronoUnit.DAYS.between(today, obligation.getDueDate());

            if (daysUntilDue == 30) createReminder(obligation, ReminderType.THIRTY_DAYS);
            else if (daysUntilDue == 7) createReminder(obligation, ReminderType.SEVEN_DAYS);
            else if (daysUntilDue == 1) createReminder(obligation, ReminderType.ONE_DAY);
            else if (daysUntilDue == 0) createReminder(obligation, ReminderType.DUE_DATE);
            else if (daysUntilDue < 0) createReminder(obligation, ReminderType.OVERDUE);
        }

        log.info("Reminder generation completed.");
    }

    private void createReminder(Obligation obligation, ReminderType type) {
        // Prevent duplicate reminders
        if (reminderRepository.existsByObligationIdAndReminderType(obligation.getId(), type)) {
            return;
        }

        Reminder reminder = Reminder.builder()
                .obligation(obligation)
                .reminderType(type)
                .scheduledFor(LocalDate.now())
                .status(ReminderStatus.SENT)
                .build();
        reminderRepository.save(reminder);

        // Create in-app notification
        String title = switch (type) {
            case THIRTY_DAYS -> "Upcoming deadline in 30 days";
            case SEVEN_DAYS -> "Deadline in 7 days";
            case ONE_DAY -> "Deadline tomorrow!";
            case DUE_DATE -> "Payment due today!";
            case OVERDUE -> "OVERDUE payment!";
        };

        String message = obligation.getDescription() != null
                ? obligation.getDescription() + " - Amount: " + obligation.getAmount() + " BGN"
                : obligation.getObligationType() + " - Amount: " + obligation.getAmount() + " BGN";

        notificationService.createNotification(obligation.getUser().getId(), title, message);
    }
}
