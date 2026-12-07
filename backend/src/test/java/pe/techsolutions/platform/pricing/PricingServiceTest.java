package pe.techsolutions.platform.pricing;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingServiceTest {

    private final PricingService service = new PricingService(List.of(
            new StandardPricing(),
            new PercentageDiscountPricing(new BigDecimal("10")),
            new DynamicPricing(Clock.systemUTC())));

    private final Product product =
            new Product(1L, "Producto", "Categoría", new BigDecimal("100.00"), 10, 3);

    @Test
    void empiezaConLaEstrategiaEstandar() {
        assertEquals("STANDARD", service.current().code());
    }

    @Test
    void listaTodasLasEstrategiasDisponibles() {
        assertEquals(3, service.available().size());
    }

    @Test
    void cambiaDeEstrategiaSinImportarMayusculas() {
        service.select("discount");

        assertEquals("DISCOUNT", service.current().code());
    }

    @Test
    void calculaElPrecioConLaEstrategiaActiva() {
        service.select("DISCOUNT");

        assertEquals(new BigDecimal("90.00"), service.priceOf(product));
    }

    @Test
    void rechazaUnaEstrategiaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> service.select("OTRA"));
    }
}