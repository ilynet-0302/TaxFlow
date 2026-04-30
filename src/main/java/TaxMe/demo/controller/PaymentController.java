package TaxMe.demo.controller;

import TaxMe.demo.dto.PaymentDto;
import TaxMe.demo.model.User;
import TaxMe.demo.repository.UserRepository;
import TaxMe.demo.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<PaymentDto>> getAll(Authentication auth,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = getUserId(auth);
        if (startDate != null && endDate != null) return ResponseEntity.ok(paymentService.getUserPaymentsByDateRange(userId, startDate, endDate));
        return ResponseEntity.ok(paymentService.getUserPayments(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDto> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPayment(id));
    }

    @PostMapping
    public ResponseEntity<PaymentDto> create(@Valid @RequestBody PaymentDto dto, Authentication auth) {
        return ResponseEntity.ok(paymentService.createPayment(dto, getUserId(auth)));
    }

    private Long getUserId(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
