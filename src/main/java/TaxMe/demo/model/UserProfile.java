package TaxMe.demo.model;

import TaxMe.demo.model.enums.UserType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserType userType;

    @Column(name = "monthly_income_estimate", precision = 12, scale = 2)
    private BigDecimal monthlyIncomeEstimate;

    @Column(name = "yearly_income_estimate", precision = 12, scale = 2)
    private BigDecimal yearlyIncomeEstimate;

    @Column(name = "has_property")
    private Boolean hasProperty;

    @Column(name = "has_vehicle")
    private Boolean hasVehicle;

    @Column(name = "self_employed")
    private Boolean selfEmployed;

    @Column(name = "reminders_enabled")
    private Boolean remindersEnabled;

    @Column(name = "preferred_reminder_method")
    private String preferredReminderMethod;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
