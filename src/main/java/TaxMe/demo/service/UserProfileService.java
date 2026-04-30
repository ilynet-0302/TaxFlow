package TaxMe.demo.service;

import TaxMe.demo.dto.UserProfileDto;
import TaxMe.demo.model.UserProfile;
import TaxMe.demo.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileDto getProfile(Long userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return toDto(profile);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UserProfileDto dto) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (dto.getUserType() != null) profile.setUserType(dto.getUserType());
        if (dto.getMonthlyIncomeEstimate() != null) profile.setMonthlyIncomeEstimate(dto.getMonthlyIncomeEstimate());
        if (dto.getYearlyIncomeEstimate() != null) profile.setYearlyIncomeEstimate(dto.getYearlyIncomeEstimate());
        if (dto.getHasProperty() != null) profile.setHasProperty(dto.getHasProperty());
        if (dto.getHasVehicle() != null) profile.setHasVehicle(dto.getHasVehicle());
        if (dto.getSelfEmployed() != null) profile.setSelfEmployed(dto.getSelfEmployed());
        if (dto.getRemindersEnabled() != null) profile.setRemindersEnabled(dto.getRemindersEnabled());
        if (dto.getPreferredReminderMethod() != null) profile.setPreferredReminderMethod(dto.getPreferredReminderMethod());

        profile = userProfileRepository.save(profile);
        return toDto(profile);
    }

    private UserProfileDto toDto(UserProfile profile) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(profile.getId());
        dto.setUserType(profile.getUserType());
        dto.setMonthlyIncomeEstimate(profile.getMonthlyIncomeEstimate());
        dto.setYearlyIncomeEstimate(profile.getYearlyIncomeEstimate());
        dto.setHasProperty(profile.getHasProperty());
        dto.setHasVehicle(profile.getHasVehicle());
        dto.setSelfEmployed(profile.getSelfEmployed());
        dto.setRemindersEnabled(profile.getRemindersEnabled());
        dto.setPreferredReminderMethod(profile.getPreferredReminderMethod());
        return dto;
    }
}
