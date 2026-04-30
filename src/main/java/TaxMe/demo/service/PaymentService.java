package TaxMe.demo.service;

import TaxMe.demo.dto.PaymentDto;
import TaxMe.demo.model.Obligation;
import TaxMe.demo.model.Payment;
import TaxMe.demo.model.enums.ObligationStatus;
import TaxMe.demo.repository.ObligationRepository;
import TaxMe.demo.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ObligationRepository obligationRepository;

    public List<PaymentDto> getUserPayments(Long userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<PaymentDto> getUserPaymentsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByUserIdAndDateRange(userId, startDate, endDate).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public PaymentDto getPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return toDto(payment);
    }

    @Transactional
    public PaymentDto createPayment(PaymentDto dto, Long userId) {
        Obligation obligation = obligationRepository.findById(dto.getObligationId())
                .orElseThrow(() -> new RuntimeException("Obligation not found"));

        if (!obligation.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        Payment payment = Payment.builder()
                .obligation(obligation)
                .paidAmount(dto.getPaidAmount())
                .paymentDate(dto.getPaymentDate())
                .note(dto.getNote())
                .proofFilePath(dto.getProofFilePath())
                .build();

        payment = paymentRepository.save(payment);

        // Mark obligation as paid
        obligation.setStatus(ObligationStatus.PAID);
        obligationRepository.save(obligation);

        return toDto(payment);
    }

    private PaymentDto toDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setObligationId(payment.getObligation().getId());
        dto.setPaidAmount(payment.getPaidAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setNote(payment.getNote());
        dto.setProofFilePath(payment.getProofFilePath());
        dto.setCreatedAt(payment.getCreatedAt() != null ? payment.getCreatedAt().toLocalDate() : null);

        Obligation obligation = payment.getObligation();
        dto.setObligationDescription(obligation.getDescription());
        dto.setObligationType(obligation.getObligationType().name());

        return dto;
    }
}
