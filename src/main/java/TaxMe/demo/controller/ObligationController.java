package TaxMe.demo.controller;

import TaxMe.demo.dto.ObligationDto;
import TaxMe.demo.model.User;
import TaxMe.demo.model.enums.ObligationStatus;
import TaxMe.demo.repository.UserRepository;
import TaxMe.demo.service.ObligationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/obligations")
@RequiredArgsConstructor
public class ObligationController {

    private final ObligationService obligationService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<ObligationDto>> getAll(Authentication auth,
            @RequestParam(required = false) ObligationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = getUserId(auth);
        if (status != null) return ResponseEntity.ok(obligationService.getUserObligationsByStatus(userId, status));
        if (startDate != null && endDate != null) return ResponseEntity.ok(obligationService.getUserObligationsByDateRange(userId, startDate, endDate));
        return ResponseEntity.ok(obligationService.getUserObligations(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ObligationDto> getOne(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(obligationService.getObligation(id, getUserId(auth)));
    }

    @PostMapping
    public ResponseEntity<ObligationDto> create(@Valid @RequestBody ObligationDto dto, Authentication auth) {
        return ResponseEntity.ok(obligationService.createObligation(dto, getUserId(auth)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ObligationDto> update(@PathVariable Long id, @Valid @RequestBody ObligationDto dto, Authentication auth) {
        return ResponseEntity.ok(obligationService.updateObligation(id, dto, getUserId(auth)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        obligationService.deleteObligation(id, getUserId(auth));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/mark-paid")
    public ResponseEntity<ObligationDto> markPaid(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(obligationService.markAsPaid(id, getUserId(auth)));
    }

    private Long getUserId(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
