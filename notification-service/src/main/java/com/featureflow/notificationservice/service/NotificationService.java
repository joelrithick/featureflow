package com.featureflow.notificationservice.service;

import com.featureflow.notificationservice.dto.NotificationResponse;
import com.featureflow.notificationservice.entity.Notification;
import com.featureflow.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public List<NotificationResponse> getAll() {
        return repository.findByOrderByCreatedAtDesc().stream()
            .map(NotificationResponse::from).toList();
    }

    public List<NotificationResponse> getUnread() {
        return repository.findByReadFalseOrderByCreatedAtDesc().stream()
            .map(NotificationResponse::from).toList();
    }

    public List<NotificationResponse> getByFlag(String flagKey) {
        return repository.findByFlagKeyOrderByCreatedAtDesc(flagKey).stream()
            .map(NotificationResponse::from).toList();
    }

    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification n = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        n.setRead(true);
        return NotificationResponse.from(repository.save(n));
    }

    @Transactional
    public int markAllRead() {
        List<Notification> unread = repository.findByReadFalseOrderByCreatedAtDesc();
        unread.forEach(n -> n.setRead(true));
        repository.saveAll(unread);
        return unread.size();
    }

    public Map<String, Object> getSummary() {
        long total = repository.count();
        long unread = repository.countByReadFalse();
        return Map.of("totalNotifications", total, "unreadCount", unread);
    }
}
