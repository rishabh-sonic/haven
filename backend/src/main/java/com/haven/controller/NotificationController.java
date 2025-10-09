package com.haven.controller;

import com.haven.dto.NotificationDto;
import com.haven.dto.PushSubscriptionRequest;
import com.haven.model.PushSubscription;
import com.haven.model.User;
import com.haven.repository.PushSubscriptionRepository;
import com.haven.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final PushSubscriptionRepository pushSubscriptionRepository;

    @Value("${app.vapid.public-key:}")
    private String vapidPublicKey;

    @GetMapping
    public ResponseEntity<Page<NotificationDto>> getNotifications(
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(notificationService.getNotifications(user.getId(), pageable));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(Map.of("count", notificationService.countUnread(user.getId())));
    }

    @PostMapping("/mark-read")
    public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal User user) {
        notificationService.markAllRead(user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/vapid-public-key")
    public ResponseEntity<Map<String, String>> vapidKey() {
        return ResponseEntity.ok(Map.of("key", vapidPublicKey));
    }

    @PostMapping("/push-subscription")
    public ResponseEntity<Void> subscribePush(
            @Valid @RequestBody PushSubscriptionRequest req,
            @AuthenticationPrincipal User user) {
        pushSubscriptionRepository.findByUserIdAndEndpoint(user.getId(), req.getEndpoint())
                .orElseGet(() -> pushSubscriptionRepository.save(PushSubscription.builder()
                        .user(user)
                        .endpoint(req.getEndpoint())
                        .p256dh(req.getP256dh())
                        .auth(req.getAuth())
                        .build()));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/push-subscription")
    public ResponseEntity<Void> unsubscribePush(
            @RequestParam String endpoint,
            @AuthenticationPrincipal User user) {
        pushSubscriptionRepository.deleteByUserIdAndEndpoint(user.getId(), endpoint);
        return ResponseEntity.noContent().build();
    }
}
