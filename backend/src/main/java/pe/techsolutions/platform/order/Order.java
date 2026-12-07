package pe.techsolutions.platform.order;

import pe.techsolutions.platform.common.ConflictException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Order {

    public enum Status {
        CREATED("creado"),
        PROCESSED("procesado"),
        CANCELLED("cancelado");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    /** Memento: una foto del estado del pedido. Solo Order puede leer su contenido. */
    public static final class Memento {
        private final Status status;
        private final BigDecimal discountPercent;
        private final String paymentGateway;
        private final String transactionId;

        private Memento(Status status, BigDecimal discountPercent, String paymentGateway, String transactionId) {
            this.status = status;
            this.discountPercent = discountPercent;
            this.paymentGateway = paymentGateway;
            this.transactionId = transactionId;
        }
    }

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final long id;
    private final List<OrderItem> items = new ArrayList<>();
    private final String createdBy;
    private final Instant createdAt;
    private Status status = Status.CREATED;
    private BigDecimal discountPercent = BigDecimal.ZERO;
    private String paymentGateway;
    private String transactionId;

    public Order(long id, List<OrderItem> items, String createdBy, Instant createdAt) {
        this.id = id;
        this.items.addAll(List.copyOf(items));
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public Order(long id, String createdBy, Instant createdAt) {
        this.id = id;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    /** Crea y agrega una línea al pedido, que es su agregado contenedor. */
    public void addItem(long productId, String productName, BigDecimal unitPrice, int quantity) {
        ensureEditable();
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        items.add(new OrderItem(productId, productName, unitPrice, quantity));
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public String getPaymentGateway() {
        return paymentGateway;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public BigDecimal getSubtotal() {
        return items.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotal() {
        BigDecimal factor = HUNDRED.subtract(discountPercent).divide(HUNDRED);
        return getSubtotal().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public void ensureEditable() {
        if (status != Status.CREATED) {
            throw new ConflictException("El pedido ya no admite cambios (estado: " + status.label() + ")");
        }
    }

    public void applyDiscount(BigDecimal percent) {
        ensureEditable();
        if (percent == null || percent.signum() < 0 || percent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        this.discountPercent = percent;
    }

    public void markProcessed(String gateway, String transaction) {
        ensureEditable();
        this.status = Status.PROCESSED;
        this.paymentGateway = gateway;
        this.transactionId = transaction;
    }

    public void cancel() {
        ensureEditable();
        this.status = Status.CANCELLED;
    }

    public Memento save() {
        return new Memento(status, discountPercent, paymentGateway, transactionId);
    }

    public void restore(Memento memento) {
        this.status = memento.status;
        this.discountPercent = memento.discountPercent;
        this.paymentGateway = memento.paymentGateway;
        this.transactionId = memento.transactionId;
    }
}
