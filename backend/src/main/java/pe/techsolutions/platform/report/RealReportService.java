package pe.techsolutions.platform.report;

import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.pricing.PricingService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

class RealReportService implements ReportService {

    private final ProductRepository products;
    private final PricingService pricing;
    private final Clock clock;

    RealReportService(ProductRepository products, PricingService pricing, Clock clock) {
        this.products = products;
        this.pricing = pricing;
        this.clock = clock;
    }

    @Override
    public FinancialReport getFinancialReport(String accessToken) {
        List<Product> all = products.findAll();

        BigDecimal baseValue = inventoryValue(all, Product::getPrice);
        BigDecimal currentValue = inventoryValue(all, pricing::priceOf);
        int lowStock = (int) all.stream().filter(Product::isLowStock).count();

        Map<String, List<Product>> byCategory = new TreeMap<>();
        for (Product product : all) {
            byCategory.computeIfAbsent(product.getCategory(), key -> new ArrayList<>()).add(product);
        }

        List<FinancialReport.CategoryLine> lines = new ArrayList<>();
        byCategory.forEach((category, items) -> lines.add(new FinancialReport.CategoryLine(
                category,
                items.size(),
                unitsOf(items),
                inventoryValue(items, pricing::priceOf))));

        return new FinancialReport(
                Instant.now(clock),
                pricing.current().label(),
                all.size(),
                unitsOf(all),
                baseValue,
                currentValue,
                lowStock,
                List.copyOf(lines));
    }

    private static int unitsOf(List<Product> items) {
        return items.stream().mapToInt(Product::getStock).sum();
    }

    private static BigDecimal inventoryValue(List<Product> items, Function<Product, BigDecimal> priceOf) {
        return items.stream()
                .map(product -> priceOf.apply(product).multiply(BigDecimal.valueOf(product.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}