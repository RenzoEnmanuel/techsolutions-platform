package pe.techsolutions.platform.report;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.pricing.PercentageDiscountPricing;
import pe.techsolutions.platform.pricing.PricingService;
import pe.techsolutions.platform.pricing.StandardPricing;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RealReportServiceTest {

    private final ProductRepository products = new ProductRepository();
    private final PricingService pricing = new PricingService(List.of(
            new StandardPricing(),
            new PercentageDiscountPricing(new BigDecimal("10"))));
    private final RealReportService service = new RealReportService(
            products, pricing, Clock.fixed(Instant.parse("2026-11-29T15:00:00Z"), ZoneOffset.UTC));

    private FinancialReport report() {
        return service.getFinancialReport("cualquier-token");
    }

    private void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Esperado " + expected + " pero fue " + actual);
    }

    @Test
    void calculaLosTotalesDelInventario() {
        FinancialReport report = report();

        assertEquals(12, report.totalProducts());
        assertEquals(279, report.totalUnits());
        assertEquals(0, report.lowStockProducts());
        assertAmount("56868.50", report.inventoryValueAtBasePrice());
    }

    @Test
    void conPrecioEstandarElValorActualIgualaAlValorBase() {
        FinancialReport report = report();

        assertAmount("56868.50", report.inventoryValueAtCurrentPrice());
        assertEquals("Precio estándar", report.pricingStrategy());
    }

    @Test
    void agrupaPorCategoriaEnOrdenAlfabetico() {
        FinancialReport report = report();

        List<String> names = report.categories().stream()
                .map(FinancialReport.CategoryLine::category)
                .toList();
        assertEquals(List.of("Accesorios", "Audio", "Computación", "Periféricos"), names);

        FinancialReport.CategoryLine computing = report.categories().get(2);
        assertEquals(3, computing.products());
        assertEquals(26, computing.units());
        assertAmount("37674.00", computing.value());
    }

    @Test
    void elValorActualSigueLaEstrategiaDePrecios() {
        pricing.select("DISCOUNT");

        FinancialReport report = report();

        assertAmount("56868.50", report.inventoryValueAtBasePrice());
        assertAmount("51181.65", report.inventoryValueAtCurrentPrice());
        assertEquals("Descuento del 10%", report.pricingStrategy());
    }

    @Test
    void cuentaLosProductosConStockBajo() {
        products.findById(1L).orElseThrow().setStock(1);

        assertEquals(1, report().lowStockProducts());
    }
}