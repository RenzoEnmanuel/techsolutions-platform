package pe.techsolutions.platform.pricing;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PercentageDiscountPricingTest {

    private Product product(String price) {
        return new Product(1L, "Producto", "Categoría", new BigDecimal(price), 10, 3);
    }

    @Test
    void aplicaElDescuentoPorcentual() {
        PercentageDiscountPricing pricing = new PercentageDiscountPricing(new BigDecimal("10"));

        assertEquals(new BigDecimal("90.00"), pricing.calculate(product("100.00")));
    }

    @Test
    void conDescuentoCeroElPrecioNoCambia() {
        PercentageDiscountPricing pricing = new PercentageDiscountPricing(BigDecimal.ZERO);

        assertEquals(new BigDecimal("100.00"), pricing.calculate(product("100.00")));
    }

    @Test
    void rechazaUnDescuentoFueraDeRango() {
        assertThrows(IllegalArgumentException.class,
                () -> new PercentageDiscountPricing(new BigDecimal("150")));
    }
}