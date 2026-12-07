package pe.techsolutions.platform.pricing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Order(2)
public class PercentageDiscountPricing implements PricingStrategy {

    public static final String CODE = "DISCOUNT";
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal percent;

    public PercentageDiscountPricing(@Value("${pricing.discount-percent:10}") BigDecimal percent) {
        if (percent.signum() < 0 || percent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        this.percent = percent;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String label() {
        return "Descuento del " + percent.stripTrailingZeros().toPlainString() + "%";
    }

    @Override
    public String description() {
        return "Se aplica un descuento porcentual sobre el precio base de todos los productos.";
    }

    @Override
    public BigDecimal calculate(Product product) {
        BigDecimal factor = HUNDRED.subtract(percent).divide(HUNDRED);
        return product.getPrice().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}