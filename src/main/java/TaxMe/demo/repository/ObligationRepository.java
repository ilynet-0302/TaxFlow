package TaxMe.demo.repository;

import TaxMe.demo.model.Obligation;
import TaxMe.demo.model.enums.ObligationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ObligationRepository extends JpaRepository<Obligation, Long> {

    Page<Obligation> findByUserId(Long userId, Pageable pageable);

    List<Obligation> findByUserId(Long userId);

    List<Obligation> findByUserIdAndStatus(Long userId, ObligationStatus status);

    @Query("SELECT o FROM Obligation o WHERE o.user.id = :userId " +
           "AND o.dueDate BETWEEN :startDate AND :endDate")
    List<Obligation> findByUserIdAndDueDateBetween(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT o FROM Obligation o WHERE o.status != 'PAID' AND o.status != 'CANCELLED' " +
           "AND o.dueDate < :today")
    List<Obligation> findOverdueObligations(@Param("today") LocalDate today);

    @Query("SELECT o FROM Obligation o WHERE o.user.id = :userId " +
           "AND o.status != 'PAID' AND o.status != 'CANCELLED' " +
           "ORDER BY o.dueDate ASC")
    List<Obligation> findUnpaidByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(o) FROM Obligation o WHERE o.user.id = :userId AND o.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") ObligationStatus status);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Obligation o WHERE o.user.id = :userId " +
           "AND o.status = 'PAID' AND YEAR(o.updatedAt) = :year")
    java.math.BigDecimal sumPaidAmountByUserIdAndYear(@Param("userId") Long userId, @Param("year") int year);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Obligation o WHERE o.user.id = :userId " +
           "AND o.status != 'PAID' AND o.status != 'CANCELLED'")
    java.math.BigDecimal sumUnpaidAmountByUserId(@Param("userId") Long userId);
}
