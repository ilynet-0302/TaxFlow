package TaxMe.demo.service;

import TaxMe.demo.dto.TaxRuleDto;
import TaxMe.demo.model.TaxRule;
import TaxMe.demo.repository.TaxRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaxRuleService {

    private final TaxRuleRepository taxRuleRepository;

    public List<TaxRuleDto> getAllRules() {
        return taxRuleRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public TaxRuleDto getRule(Long id) {
        return toDto(taxRuleRepository.findById(id).orElseThrow(() -> new RuntimeException("Tax rule not found")));
    }

    @Transactional
    public TaxRuleDto createRule(TaxRuleDto dto) {
        TaxRule rule = new TaxRule();
        mapDto(rule, dto);
        rule.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        return toDto(taxRuleRepository.save(rule));
    }

    @Transactional
    public TaxRuleDto updateRule(Long id, TaxRuleDto dto) {
        TaxRule rule = taxRuleRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        mapDto(rule, dto);
        return toDto(taxRuleRepository.save(rule));
    }

    @Transactional
    public void deleteRule(Long id) { taxRuleRepository.deleteById(id); }

    @Transactional
    public TaxRuleDto toggleRule(Long id, boolean enabled) {
        TaxRule rule = taxRuleRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        rule.setEnabled(enabled);
        return toDto(taxRuleRepository.save(rule));
    }

    private void mapDto(TaxRule r, TaxRuleDto d) {
        r.setName(d.getName()); r.setObligationType(d.getObligationType()); r.setUserType(d.getUserType());
        r.setRate(d.getRate()); r.setFixedAmount(d.getFixedAmount()); r.setDueDay(d.getDueDay());
        r.setDueMonth(d.getDueMonth()); r.setRecurrenceType(d.getRecurrenceType());
        r.setActiveFrom(d.getActiveFrom()); r.setActiveTo(d.getActiveTo());
        r.setSourceUrl(d.getSourceUrl()); r.setDescription(d.getDescription());
        if (d.getEnabled() != null) r.setEnabled(d.getEnabled());
    }

    private TaxRuleDto toDto(TaxRule r) {
        TaxRuleDto d = new TaxRuleDto(); d.setId(r.getId()); d.setName(r.getName());
        d.setObligationType(r.getObligationType()); d.setUserType(r.getUserType());
        d.setRate(r.getRate()); d.setFixedAmount(r.getFixedAmount()); d.setDueDay(r.getDueDay());
        d.setDueMonth(r.getDueMonth()); d.setRecurrenceType(r.getRecurrenceType());
        d.setActiveFrom(r.getActiveFrom()); d.setActiveTo(r.getActiveTo());
        d.setSourceUrl(r.getSourceUrl()); d.setDescription(r.getDescription()); d.setEnabled(r.getEnabled());
        return d;
    }
}
