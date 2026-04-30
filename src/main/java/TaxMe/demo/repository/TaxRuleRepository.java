package TaxMe.demo.repository;

import TaxMe.demo.model.TaxRule;
import TaxMe.demo.model.enums.ObligationType;
import TaxMe.demo.model.enums.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaxRuleRepository extends JpaRepository<TaxRule, Long> {

    List<TaxRule> findByEnabledTrue();

    List<TaxRule> findByObligationType(ObligationType obligationType);

    List<TaxRule> findByUserType(UserType userType);

    @Query("SELECT t FROM TaxRule t WHERE t.enabled = true " +
           "AND (t.activeFrom IS NULL OR t.activeFrom <= :date) " +
           "AND (t.activeTo IS NULL OR t.activeTo >= :date)")
    List<TaxRule> findActiveRules(@Param("date") LocalDate date);

    @Query("SELECT t FROM TaxRule t WHERE t.enabled = true " +
           "AND t.obligationType = :type " +
           "AND (t.userType IS NULL OR t.userType = :userType) " +
           "AND (t.activeFrom IS NULL OR t.activeFrom <= :date) " +
           "AND (t.activeTo IS NULL OR t.activeTo >= :date)")
    List<TaxRule> findActiveRulesByTypeAndUserType(
            @Param("type") ObligationType type,
            @Param("userType") UserType userType,
            @Param("date") LocalDate date);
}
