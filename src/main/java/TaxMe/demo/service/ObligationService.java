package TaxMe.demo.service;

import TaxMe.demo.dto.ObligationDto;
import TaxMe.demo.model.Obligation;
import TaxMe.demo.model.User;
import TaxMe.demo.model.TaxRule;
import TaxMe.demo.model.enums.ObligationStatus;
import TaxMe.demo.repository.ObligationRepository;
import TaxMe.demo.repository.TaxRuleRepository;
import TaxMe.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ObligationService {

    private final ObligationRepository obligationRepository;
    private final UserRepository userRepository;
    private final TaxRuleRepository taxRuleRepository;

    public List<ObligationDto> getUserObligations(Long userId) {
        return obligationRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Page<ObligationDto> getUserObligationsPaged(Long userId, Pageable pageable) {
        return obligationRepository.findByUserId(userId, pageable)
                .map(this::toDto);
    }

    public List<ObligationDto> getUserObligationsByStatus(Long userId, ObligationStatus status) {
        return obligationRepository.findByUserIdAndStatus(userId, status).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ObligationDto> getUserObligationsByDateRange(Long userId, LocalDate start, LocalDate end) {
        return obligationRepository.findByUserIdAndDueDateBetween(userId, start, end).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ObligationDto getObligation(Long id, Long userId) {
        Obligation obligation = obligationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Obligation not found"));
        if (!obligation.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return toDto(obligation);
    }

    @Transactional
    public ObligationDto createObligation(ObligationDto dto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Obligation obligation = new Obligation();
        obligation.setUser(user);
        obligation.setObligationType(dto.getObligationType());
        obligation.setAmount(dto.getAmount());
        obligation.setDueDate(dto.getDueDate());
        obligation.setStatus(dto.getStatus() != null ? dto.getStatus() : ObligationStatus.UPCOMING);
        obligation.setDescription(dto.getDescription());
        obligation.setNotes(dto.getNotes());

        if (dto.getTaxRuleId() != null) {
            TaxRule rule = taxRuleRepository.findById(dto.getTaxRuleId()).orElse(null);
            obligation.setTaxRule(rule);
        }

        obligation = obligationRepository.save(obligation);
        return toDto(obligation);
    }

    @Transactional
    public ObligationDto updateObligation(Long id, ObligationDto dto, Long userId) {
        Obligation obligation = obligationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Obligation not found"));
        if (!obligation.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        obligation.setObligationType(dto.getObligationType());
        obligation.setAmount(dto.getAmount());
        obligation.setDueDate(dto.getDueDate());
        if (dto.getStatus() != null) {
            obligation.setStatus(dto.getStatus());
        }
        obligation.setDescription(dto.getDescription());
        obligation.setNotes(dto.getNotes());

        obligation = obligationRepository.save(obligation);
        return toDto(obligation);
    }

    @Transactional
    public void deleteObligation(Long id, Long userId) {
        Obligation obligation = obligationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Obligation not found"));
        if (!obligation.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        obligationRepository.delete(obligation);
    }

    @Transactional
    public ObligationDto markAsPaid(Long id, Long userId) {
        Obligation obligation = obligationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Obligation not found"));
        if (!obligation.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        obligation.setStatus(ObligationStatus.PAID);
        obligation = obligationRepository.save(obligation);
        return toDto(obligation);
    }

    /**
     * Automatically marks obligations as overdue when the due date has passed.
     * Called by the scheduler.
     */
    @Transactional
    public void markOverdueObligations() {
        List<Obligation> overdueObligations = obligationRepository.findOverdueObligations(LocalDate.now());
        for (Obligation obligation : overdueObligations) {
            obligation.setStatus(ObligationStatus.OVERDUE);
            obligationRepository.save(obligation);
        }
    }

    private ObligationDto toDto(Obligation obligation) {
        ObligationDto dto = new ObligationDto();
        dto.setId(obligation.getId());
        dto.setObligationType(obligation.getObligationType());
        dto.setAmount(obligation.getAmount());
        dto.setDueDate(obligation.getDueDate());
        dto.setStatus(obligation.getStatus());
        dto.setDescription(obligation.getDescription());
        dto.setNotes(obligation.getNotes());
        dto.setCreatedAt(obligation.getCreatedAt() != null ? obligation.getCreatedAt().toLocalDate() : null);

        if (obligation.getTaxRule() != null) {
            dto.setTaxRuleId(obligation.getTaxRule().getId());
            dto.setTaxRuleName(obligation.getTaxRule().getName());
        }

        return dto;
    }
}
