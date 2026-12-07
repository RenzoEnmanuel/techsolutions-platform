package pe.techsolutions.platform.order;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.common.ConflictException;
import pe.techsolutions.platform.common.NotFoundException;
import pe.techsolutions.platform.inventory.InventoryService;
import pe.techsolutions.platform.payment.PaymentService;
import pe.techsolutions.platform.payment.PayPalAdapter;
import pe.techsolutions.platform.payment.PlinAdapter;
import pe.techsolutions.platform.payment.YapeAdapter;
import pe.techsolutions.platform.payment.external.PayPalClient;
import pe.techsolutions.platform.payment.external.PlinClient;
import pe.techsolutions.platform.payment.external.YapeClient;
import pe.techsolutions.platform.pricing.PricingService;
import pe.techsolutions.platform.pricing.StandardPricing;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    // El producto 4 (Mouse inalámbrico) cuesta S/ 49.90 y arranca con stock 40 y mínimo 10.
    private static final long MOUSE_ID = 4L;

    private final ProductRepository products = new ProductRepository();
    private final InventoryService inventory = new InventoryService(products, List.of());
    private final OrderService service = new OrderService(
            new OrderRepository(),
            products,
            new PricingService(List.of(new StandardPricing())),
            inventory,
            new PaymentService(List.of(
                    new PayPalAdapter(new PayPalClient()),
                    new YapeAdapter(new YapeClient()),
                    new PlinAdapter(new PlinClient()))),
            Clock.systemUTC());
    private final User seller = new User(5, "vendedor", "Leydi Giudelia Vargas Torres", Role.VENDEDOR);

    private OrderView createMouseOrder(int quantity) {
        return service.create(List.of(new OrderLineRequest(MOUSE_ID, quantity)), seller);
    }

    @Test
    void creaUnPedidoConLosPreciosVigentes() {
        OrderView view = createMouseOrder(2);

        assertEquals(Order.Status.CREATED, view.status());
        assertEquals(0, new BigDecimal("99.80").compareTo(view.subtotal()));
        assertEquals(1, view.history().size());
        assertFalse(view.canUndo());
    }

    @Test
    void juntaLosProductosRepetidos() {
        OrderView view = service.create(
                List.of(new OrderLineRequest(MOUSE_ID, 1), new OrderLineRequest(MOUSE_ID, 2)), seller);

        assertEquals(1, view.items().size());
        assertEquals(3, view.items().get(0).quantity());
    }

    @Test
    void rechazaUnPedidoSinProductos() {
        assertThrows(IllegalArgumentException.class, () -> service.create(List.of(), seller));
        assertThrows(IllegalArgumentException.class, () -> service.create(null, seller));
    }

    @Test
    void rechazaCantidadesInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> createMouseOrder(0));
    }

    @Test
    void rechazaProductosInexistentes() {
        assertThrows(NotFoundException.class,
                () -> service.create(List.of(new OrderLineRequest(999L, 1)), seller));
    }

    @Test
    void aplicaUnDescuentoYLoRegistraEnElHistorial() {
        OrderView created = createMouseOrder(2);

        OrderView updated = service.applyDiscount(created.id(), new BigDecimal("10"), seller);

        assertEquals(0, new BigDecimal("89.82").compareTo(updated.total()));
        assertTrue(updated.canUndo());
        assertEquals(2, updated.history().size());
    }

    @Test
    void procesaElPedidoDescuentaElStockYCobra() {
        OrderView created = createMouseOrder(2);

        OrderView processed = service.process(created.id(), "YAPE", "987654321", seller);

        assertEquals(Order.Status.PROCESSED, processed.status());
        assertEquals("YAPE", processed.paymentGateway());
        assertNotNull(processed.transactionId());
        assertEquals(38, inventory.stockOf(MOUSE_ID));
    }

    @Test
    void noProcesaSiElPagoEsRechazado() {
        OrderView created = createMouseOrder(2);

        assertThrows(ConflictException.class,
                () -> service.process(created.id(), "YAPE", "123", seller));

        OrderView current = service.find(created.id());
        assertEquals(Order.Status.CREATED, current.status());
        assertEquals(40, inventory.stockOf(MOUSE_ID));
        assertFalse(current.canUndo());
    }

    @Test
    void noProcesaSiNoHayStockSuficiente() {
        OrderView created = createMouseOrder(100);

        assertThrows(ConflictException.class,
                () -> service.process(created.id(), "PAYPAL", "cliente@correo.com", seller));

        assertEquals(Order.Status.CREATED, service.find(created.id()).status());
        assertEquals(40, inventory.stockOf(MOUSE_ID));
    }

    @Test
    void deshacerElProcesamientoDevuelveElStock() {
        OrderView created = createMouseOrder(2);
        service.process(created.id(), "YAPE", "987654321", seller);

        OrderView undone = service.undo(created.id(), seller);

        assertEquals(Order.Status.CREATED, undone.status());
        assertNull(undone.transactionId());
        assertEquals(40, inventory.stockOf(MOUSE_ID));
    }

    @Test
    void cancelaUnPedidoYYaNoAdmiteCambios() {
        OrderView created = createMouseOrder(1);

        OrderView cancelled = service.cancel(created.id(), seller);

        assertEquals(Order.Status.CANCELLED, cancelled.status());
        assertThrows(ConflictException.class,
                () -> service.applyDiscount(created.id(), BigDecimal.TEN, seller));
    }

    @Test
    void deshacerLaCancelacionReabreElPedido() {
        OrderView created = createMouseOrder(1);
        service.cancel(created.id(), seller);

        OrderView reopened = service.undo(created.id(), seller);

        assertEquals(Order.Status.CREATED, reopened.status());
    }

    @Test
    void deshaceVariasAccionesEnOrdenInverso() {
        OrderView created = createMouseOrder(1);
        service.applyDiscount(created.id(), new BigDecimal("10"), seller);
        service.cancel(created.id(), seller);

        OrderView afterFirstUndo = service.undo(created.id(), seller);
        assertEquals(Order.Status.CREATED, afterFirstUndo.status());
        assertEquals(0, new BigDecimal("10").compareTo(afterFirstUndo.discountPercent()));

        OrderView afterSecondUndo = service.undo(created.id(), seller);
        assertEquals(0, BigDecimal.ZERO.compareTo(afterSecondUndo.discountPercent()));

        assertThrows(ConflictException.class, () -> service.undo(created.id(), seller));
    }

    @Test
    void elProcesamientoDisparaLaAlertaDeStockBajo() {
        List<Product> alerts = new ArrayList<>();
        inventory.attach(alerts::add);
        OrderView created = createMouseOrder(35);

        service.process(created.id(), "PAYPAL", "cliente@correo.com", seller);

        assertEquals(1, alerts.size());
        assertEquals(MOUSE_ID, alerts.get(0).getId());
    }
}