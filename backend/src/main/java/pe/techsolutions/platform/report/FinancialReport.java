package pe.techsolutions.platform.report;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record FinancialReport(
        Instant generatedAt,
        String pricingStrategy,
        int totalProducts,
        int totalUnits,
        BigDecimal inventoryValueAtBasePrice,
        BigDecimal inventoryValueAtCurrentPrice,
        int lowStockProducts,
        List<CategoryLine> categories) {

    public record CategoryLine(String category, int products, int units, BigDecimal value) {
    }
}