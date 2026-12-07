package pe.techsolutions.platform.pricing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;

@Component
@Order(1)
public class StandardPricing implements PricingStrategy {

    public static final String CODE = "STANDARD";

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String label() {
        return "Precio estándar";
    }

    @Override
    public String description() {
        return "Se cobra el precio base de cada producto.";
    }

    @Override
    public BigDecimal calculate(Product product) {
        return product.getPrice();
    }
}