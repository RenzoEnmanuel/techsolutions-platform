package pe.techsolutions.platform.pricing;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StandardPricingTest {

    @Test
    void devuelveElPrecioBase() {
        Product product = new Product(1L, "Mouse", "Periféricos", new BigDecimal("49.90"), 10, 3);

        assertEquals(new BigDecimal("49.90"), new StandardPricing().calculate(product));
    }
}