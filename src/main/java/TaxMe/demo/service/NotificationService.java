package TaxMe.demo.service;

import TaxMe.demo.dto.NotificationDto;
import TaxMe.demo.model.Notification;
import TaxMe.demo.model.User;
import TaxMe.demo.repository.NotificationRepository;
import TaxMe.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public List<NotificationDto> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadStatusFalse(userId);
    }

    @Transactional
    public void markAsRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        n.setReadStatus(true);
        notificationRepository.save(n);
    }

    @Transactional
    public void createNotification(Long userId, String title, String message) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Notification n = Notification.builder()
                .user(user).title(title).message(message).readStatus(false).build();
        notificationRepository.save(n);
    }

    private NotificationDto toDto(Notification n) {
        NotificationDto dto = new NotificationDto();
        dto.setId(n.getId()); dto.setTitle(n.getTitle());
        dto.setMessage(n.getMessage()); dto.setReadStatus(n.getReadStatus());
        dto.setCreatedAt(n.getCreatedAt());
        return dto;
    }
}
