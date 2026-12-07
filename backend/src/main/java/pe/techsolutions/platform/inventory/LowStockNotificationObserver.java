package pe.techsolutions.platform.inventory;

import org.springframework.stereotype.Component;
import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.notification.NotificationService;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;
import pe.techsolutions.platform.user.UserRepository;

import java.util.List;

@Component
public class LowStockNotificationObserver implements StockObserver {

    private static final List<Role> RECIPIENT_ROLES = List.of(Role.GERENTE, Role.COMPRAS);

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public LowStockNotificationObserver(UserRepository userRepository,
                                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    public void onLowStock(Product product) {
        String message = product.isOutOfStock()
        ? "Sin stock: %s se agotó (mínimo %d)."
                .formatted(product.getName(), product.getMinStock())
        : "Stock bajo: %s tiene %d unidades (mínimo %d)."
                .formatted(product.getName(), product.getStock(), product.getMinStock());

        for (Role role : RECIPIENT_ROLES) {
            for (User user : userRepository.findByRole(role)) {
                notificationService.send(user, message);
            }
        }
    }
}