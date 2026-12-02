package com.featureflow.notificationservice.repository;

import com.featureflow.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByOrderByCreatedAtDesc();
    List<Notification> findByFlagKeyOrderByCreatedAtDesc(String flagKey);
    List<Notification> findByReadFalseOrderByCreatedAtDesc();
    long countByReadFalse();
}
