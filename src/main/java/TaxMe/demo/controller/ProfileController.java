package TaxMe.demo.controller;

import TaxMe.demo.dto.UserProfileDto;
import TaxMe.demo.model.User;
import TaxMe.demo.repository.UserRepository;
import TaxMe.demo.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserProfileService userProfileService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<UserProfileDto> getProfile(Authentication auth) {
        return ResponseEntity.ok(userProfileService.getProfile(getUserId(auth)));
    }

    @PutMapping
    public ResponseEntity<UserProfileDto> updateProfile(@RequestBody UserProfileDto dto, Authentication auth) {
        return ResponseEntity.ok(userProfileService.updateProfile(getUserId(auth), dto));
    }

    private Long getUserId(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
