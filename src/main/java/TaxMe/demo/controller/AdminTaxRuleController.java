package TaxMe.demo.controller;

import TaxMe.demo.dto.TaxRuleDto;
import TaxMe.demo.service.TaxRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tax-rules")
@RequiredArgsConstructor
public class AdminTaxRuleController {

    private final TaxRuleService taxRuleService;

    @GetMapping
    public ResponseEntity<List<TaxRuleDto>> getAll() {
        return ResponseEntity.ok(taxRuleService.getAllRules());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxRuleDto> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(taxRuleService.getRule(id));
    }

    @PostMapping
    public ResponseEntity<TaxRuleDto> create(@Valid @RequestBody TaxRuleDto dto) {
        return ResponseEntity.ok(taxRuleService.createRule(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxRuleDto> update(@PathVariable Long id, @Valid @RequestBody TaxRuleDto dto) {
        return ResponseEntity.ok(taxRuleService.updateRule(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taxRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<TaxRuleDto> enable(@PathVariable Long id) {
        return ResponseEntity.ok(taxRuleService.toggleRule(id, true));
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<TaxRuleDto> disable(@PathVariable Long id) {
        return ResponseEntity.ok(taxRuleService.toggleRule(id, false));
    }
}
