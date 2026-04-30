package TaxMe.demo.controller;

import TaxMe.demo.dto.DashboardDto;
import TaxMe.demo.model.User;
import TaxMe.demo.repository.UserRepository;
import TaxMe.demo.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<DashboardDto> getDashboard(Authentication auth) {
        Long userId = getUserId(auth);
        return ResponseEntity.ok(dashboardService.getDashboard(userId));
    }

    private Long getUserId(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
