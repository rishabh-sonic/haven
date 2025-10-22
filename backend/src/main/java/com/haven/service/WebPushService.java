package com.haven.service;

import com.haven.model.PushSubscription;
import com.haven.repository.PushSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import nl.martijndwars.webpush.Subscription;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebPushService {

    private final PushSubscriptionRepository pushSubscriptionRepository;

    @Value("${app.vapid.public-key:}")
    private String vapidPublicKey;

    @Value("${app.vapid.private-key:}")
    private String vapidPrivateKey;

    @Value("${app.vapid.subject}")
    private String vapidSubject;

    @Async
    public void sendPushNotification(Long userId, String message) {
        if (vapidPublicKey.isBlank() || vapidPrivateKey.isBlank()) return;

        List<PushSubscription> subs = pushSubscriptionRepository.findByUserId(userId);
        if (subs.isEmpty()) return;

        try {
            PushService pushService = new PushService(vapidPublicKey, vapidPrivateKey, vapidSubject);
            for (PushSubscription sub : subs) {
                try {
                    Subscription subscription = new Subscription(
                            sub.getEndpoint(),
                            new Subscription.Keys(sub.getP256dh(), sub.getAuth()));
                    pushService.send(new Notification(subscription, message));
                } catch (Exception e) {
                    log.warn("Web push failed for sub {}: {}", sub.getId(), e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("PushService init failed: {}", e.getMessage());
        }
    }
}
