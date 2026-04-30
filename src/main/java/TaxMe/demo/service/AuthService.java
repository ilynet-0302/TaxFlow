package TaxMe.demo.service;

import TaxMe.demo.dto.AuthResponse;
import TaxMe.demo.dto.LoginRequest;
import TaxMe.demo.dto.RegisterRequest;
import TaxMe.demo.model.User;
import TaxMe.demo.model.UserProfile;
import TaxMe.demo.model.enums.UserRole;
import TaxMe.demo.repository.UserProfileRepository;
import TaxMe.demo.repository.UserRepository;
import TaxMe.demo.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.USER)
                .build();

        user = userRepository.save(user);

        // Create default profile
        UserProfile profile = UserProfile.builder()
                .user(user)
                .remindersEnabled(true)
                .preferredReminderMethod("EMAIL")
                .hasProperty(false)
                .hasVehicle(false)
                .selfEmployed(false)
                .build();
        userProfileRepository.save(profile);

        String token = tokenProvider.generateToken(user.getEmail());

        return new AuthResponse(token, user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getId());
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new AuthResponse(token, user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getId());
    }
}
