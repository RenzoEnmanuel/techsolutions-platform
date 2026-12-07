package pe.techsolutions.platform.inventory;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.notification.NotificationService;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;
import pe.techsolutions.platform.user.UserRepository;

import java.math.BigDecimal;
import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LowStockNotificationObserverTest {

    private final UserRepository users = new UserRepository();
    private final NotificationService notifications = new NotificationService(Clock.systemUTC());
    private final LowStockNotificationObserver observer =
            new LowStockNotificationObserver(users, notifications);
    private final Product product =
            new Product(1L, "Laptop 14 pulgadas 8GB", "Computación", new BigDecimal("1899.00"), 2, 3);

    @Test
    void avisaSoloAlGerenteYAlAreaDeCompras() {
        observer.onLowStock(product);

        for (User user : users.findAll()) {
            int expected = (user.role() == Role.GERENTE || user.role() == Role.COMPRAS) ? 1 : 0;
            assertEquals(expected, notifications.findByUser(user.id()).size(),
                    "Usuario: " + user.username());
        }
    }

    @Test
    void elMensajeIndicaProductoStockYMinimo() {
        observer.onLowStock(product);

        long gerenteId = users.findByRole(Role.GERENTE).get(0).id();
        String message = notifications.findByUser(gerenteId).get(0).message();

        assertTrue(message.contains("Laptop 14 pulgadas 8GB"));
        assertTrue(message.contains("2 unidades"));
        assertTrue(message.contains("mínimo 3"));
    }

    @Test
    void elMensajeIndicaSinStockCuandoElProductoSeAgota() {
        Product agotado =
            new Product(1L, "Laptop 14 pulgadas 8GB", "Computación", new BigDecimal("1899.00"), 0, 3);
        observer.onLowStock(agotado);

        long gerenteId = users.findByRole(Role.GERENTE).get(0).id();
        String message = notifications.findByUser(gerenteId).get(0).message();

        assertTrue(message.contains("Sin stock"));
        assertTrue(message.contains("Laptop 14 pulgadas 8GB"));
    }

}