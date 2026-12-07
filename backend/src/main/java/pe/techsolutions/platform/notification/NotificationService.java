package pe.techsolutions.platform.notification;

import org.springframework.stereotype.Service;
import pe.techsolutions.platform.user.User;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class NotificationService {

    private final List<Notification> notifications = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final Clock clock;

    public NotificationService(Clock clock) {
        this.clock = clock;
    }

    public Notification send(User user, String message) {
        Notification notification =
                new Notification(sequence.incrementAndGet(), user.id(), message, Instant.now(clock));
        notifications.add(notification);
        return notification;
    }

    public List<Notification> findByUser(long userId) {
        return notifications.stream()
                .filter(notification -> notification.userId() == userId)
                .sorted(Comparator.comparingLong(Notification::id).reversed())
                .toList();
    }
}