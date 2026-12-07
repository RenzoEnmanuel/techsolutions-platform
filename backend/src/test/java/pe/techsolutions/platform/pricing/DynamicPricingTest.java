package pe.techsolutions.platform.pricing;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DynamicPricingTest {

    private final DynamicPricing offSeason = new DynamicPricing(clockAt("2026-03-15T12:00:00Z"));
    private final DynamicPricing peakSeason = new DynamicPricing(clockAt("2026-12-10T12:00:00Z"));

    private Clock clockAt(String instant) {
        return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
    }

    private Product product(int stock, int minStock) {
        return new Product(1L, "Producto", "Categoría", new BigDecimal("100.00"), stock, minStock);
    }

    @Test
    void subeElPrecioCuandoElStockEstaBajo() {
        assertEquals(new BigDecimal("110.00"), offSeason.calculate(product(2, 5)));
    }

    @Test
    void bajaElPrecioCuandoHayExcesoDeStock() {
        assertEquals(new BigDecimal("95.00"), offSeason.calculate(product(9, 3)));
    }

    @Test
    void mantieneElPrecioConStockNormal() {
        assertEquals(new BigDecimal("100.00"), offSeason.calculate(product(5, 3)));
    }

    @Test
    void subeElPrecioEnTemporadaAlta() {
        assertEquals(new BigDecimal("105.00"), peakSeason.calculate(product(5, 3)));
    }

    @Test
    void combinaDemandaYTemporada() {
        assertEquals(new BigDecimal("115.50"), peakSeason.calculate(product(2, 5)));
    }

    @Test
    void sinStockMinimoNoSeConsideraExceso() {
        assertEquals(new BigDecimal("100.00"), offSeason.calculate(product(5, 0)));
    }
}