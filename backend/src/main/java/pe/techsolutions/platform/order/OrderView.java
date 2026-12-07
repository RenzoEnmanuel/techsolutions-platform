package pe.techsolutions.platform.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderView(
        long id,
        Order.Status status,
        List<OrderItem> items,
        BigDecimal discountPercent,
        BigDecimal subtotal,
        BigDecimal total,
        String paymentGateway,
        String transactionId,
        String createdBy,
        Instant createdAt,
        boolean canUndo,
        List<OrderHistory.Entry> history) {

    static OrderView of(Order order, OrderHistory history) {
        return new OrderView(
                order.getId(),
                order.getStatus(),
                order.getItems(),
                order.getDiscountPercent(),
                order.getSubtotal(),
                order.getTotal(),
                order.getPaymentGateway(),
                order.getTransactionId(),
                order.getCreatedBy(),
                order.getCreatedAt(),
                history.canUndo(),
                history.entries());
    }
}