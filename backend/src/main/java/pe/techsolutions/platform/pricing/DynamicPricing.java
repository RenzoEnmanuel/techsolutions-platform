package pe.techsolutions.platform.pricing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Month;
import java.util.Set;

@Component
@Order(3)
public class DynamicPricing implements PricingStrategy {

    public static final String CODE = "DYNAMIC";

    private static final BigDecimal LOW_STOCK_FACTOR = new BigDecimal("1.10");
    private static final BigDecimal EXCESS_STOCK_FACTOR = new BigDecimal("0.95");
    private static final BigDecimal PEAK_SEASON_FACTOR = new BigDecimal("1.05");
    private static final int EXCESS_STOCK_MULTIPLIER = 3;
    private static final Set<Month> PEAK_MONTHS = Set.of(Month.NOVEMBER, Month.DECEMBER);

    private final Clock clock;

    public DynamicPricing(Clock clock) {
        this.clock = clock;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String label() {
        return "Precio dinámico";
    }

    @Override
    public String description() {
        return "Ajusta el precio según la demanda (stock) y la temporada del año.";
    }

    @Override
    public BigDecimal calculate(Product product) {
        return product.getPrice()
                .multiply(demandFactor(product))
                .multiply(seasonFactor())
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal demandFactor(Product product) {
        if (product.isLowStock()) {
            return LOW_STOCK_FACTOR;
        }
        boolean excess = product.getMinStock() > 0
                && product.getStock() >= product.getMinStock() * EXCESS_STOCK_MULTIPLIER;
        return excess ? EXCESS_STOCK_FACTOR : BigDecimal.ONE;
    }

    private BigDecimal seasonFactor() {
        Month month = LocalDate.now(clock).getMonth();
        return PEAK_MONTHS.contains(month) ? PEAK_SEASON_FACTOR : BigDecimal.ONE;
    }
}