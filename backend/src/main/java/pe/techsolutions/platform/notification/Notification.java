package pe.techsolutions.platform.notification;

import java.time.Instant;

public record Notification(long id, long userId, String message, Instant createdAt) {
}