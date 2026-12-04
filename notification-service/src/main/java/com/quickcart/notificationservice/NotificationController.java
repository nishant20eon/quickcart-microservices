package com.quickcart.notificationservice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/notifications")
@Tag(
        name = "Notification API",
        description = "Order notification management"
)
public class NotificationController {
    private static final Logger log =
            LoggerFactory.getLogger(NotificationController.class);
    private final Map<Long, Notification> sent = new ConcurrentHashMap<>();

    @GetMapping
    @Operation(summary = "Get all notifications")
    public Collection<Notification> all() {

        Collection<Notification> values = sent.values();

        log.info("Fetching all notifications. Total count={}", values.size());

        return values;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Send order confirmation notification")
    public Notification send(@RequestBody NotificationRequest r) {
        log.info(
                "Sending notification for orderId={}, recipient={}",
                r.orderId(),
                r.recipient()
        );
        Notification n = new Notification(r.orderId(), r.recipient(), r.subject(), r.message(), "ACCEPTED", Instant.now());
        sent.put(r.orderId(), n);
        log.info(
                "Notification accepted for orderId={}",
                r.orderId()
        );
        return n;
    }

    record NotificationRequest(Long orderId, String recipient, String subject, String message) {
    }

    record Notification(Long orderId, String recipient, String subject, String message, String status,
                        Instant createdAt) {
    }
}
