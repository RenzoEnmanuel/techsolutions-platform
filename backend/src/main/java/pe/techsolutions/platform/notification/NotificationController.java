package pe.techsolutions.platform.notification;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.auth.AccessGuard;
import pe.techsolutions.platform.user.User;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final AccessGuard accessGuard;

    public NotificationController(NotificationService notificationService, AccessGuard accessGuard) {
        this.notificationService = notificationService;
        this.accessGuard = accessGuard;
    }

    @GetMapping
    public List<Notification> list(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = accessGuard.authenticated(authorization);
        return notificationService.findByUser(user.id());
    }
}