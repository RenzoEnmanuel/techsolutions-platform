package pe.techsolutions.platform.order;

import java.math.BigDecimal;

public record OrderItem(long productId, String productName, BigDecimal unitPrice, int quantity) {

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}