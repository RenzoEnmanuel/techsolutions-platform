package pe.techsolutions.platform.order;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.common.ConflictException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    private Order newOrder() {
        List<OrderItem> items = List.of(
                new OrderItem(1L, "Mouse", new BigDecimal("100.00"), 2),
                new OrderItem(2L, "Teclado", new BigDecimal("50.00"), 1));
        return new Order(1L, items, "Leydi Giudelia Vargas Torres", Instant.EPOCH);
    }

    @Test
    void calculaSubtotalYTotalConDescuento() {
        Order order = newOrder();
        order.applyDiscount(new BigDecimal("10"));

        assertEquals(0, new BigDecimal("250.00").compareTo(order.getSubtotal()));
        assertEquals(0, new BigDecimal("225.00").compareTo(order.getTotal()));
    }

    @Test
    void restauraElEstadoAnteriorDesdeUnMemento() {
        Order order = newOrder();
        Order.Memento before = order.save();

        order.applyDiscount(new BigDecimal("20"));
        order.cancel();
        order.restore(before);

        assertEquals(Order.Status.CREATED, order.getStatus());
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getDiscountPercent()));
    }

    @Test
    void elMementoRestauraTambienLosDatosDelPago() {
        Order order = newOrder();
        Order.Memento before = order.save();

        order.markProcessed("YAPE", "YP-1");
        assertEquals("YAPE", order.getPaymentGateway());

        order.restore(before);
        assertNull(order.getPaymentGateway());
        assertNull(order.getTransactionId());
    }

    @Test
    void noPermiteCambiosEnUnPedidoCancelado() {
        Order order = newOrder();
        order.cancel();

        assertThrows(ConflictException.class, () -> order.applyDiscount(BigDecimal.TEN));
    }

    @Test
    void rechazaDescuentosFueraDeRango() {
        Order order = newOrder();

        assertThrows(IllegalArgumentException.class, () -> order.applyDiscount(new BigDecimal("101")));
        assertThrows(IllegalArgumentException.class, () -> order.applyDiscount(new BigDecimal("-1")));
    }
}