package TaxMe.demo.repository;

import TaxMe.demo.model.Reminder;
import TaxMe.demo.model.enums.ReminderStatus;
import TaxMe.demo.model.enums.ReminderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    @Query("SELECT r FROM Reminder r WHERE r.obligation.user.id = :userId " +
           "ORDER BY r.scheduledFor DESC")
    List<Reminder> findByUserId(@Param("userId") Long userId);

    List<Reminder> findByObligationIdAndReminderType(Long obligationId, ReminderType reminderType);

    @Query("SELECT r FROM Reminder r WHERE r.status = 'PENDING' " +
           "AND r.scheduledFor <= :today")
    List<Reminder> findPendingRemindersForToday(@Param("today") LocalDate today);

    boolean existsByObligationIdAndReminderType(Long obligationId, ReminderType reminderType);
}
