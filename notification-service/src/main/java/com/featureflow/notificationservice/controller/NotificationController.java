package com.featureflow.notificationservice.controller;

import com.featureflow.notificationservice.dto.NotificationResponse;
import com.featureflow.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Flag lifecycle notifications stored in PostgreSQL")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Get all notifications (newest first)")
    public ResponseEntity<List<NotificationResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/unread")
    @Operation(summary = "Get unread notifications")
    public ResponseEntity<List<NotificationResponse>> getUnread() {
        return ResponseEntity.ok(service.getUnread());
    }

    @GetMapping("/summary")
    @Operation(summary = "Get notification summary counts")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(service.getSummary());
    }

    @GetMapping("/flags/{flagKey}")
    @Operation(summary = "Get notifications for a specific flag")
    public ResponseEntity<List<NotificationResponse>> getByFlag(@PathVariable String flagKey) {
        return ResponseEntity.ok(service.getByFlag(flagKey));
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<NotificationResponse> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(service.markRead(id));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<Map<String, Object>> markAllRead() {
        int count = service.markAllRead();
        return ResponseEntity.ok(Map.of("markedRead", count));
    }
}
