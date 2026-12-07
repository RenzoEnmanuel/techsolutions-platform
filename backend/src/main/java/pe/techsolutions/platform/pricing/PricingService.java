package pe.techsolutions.platform.pricing;

import org.springframework.stereotype.Service;
import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PricingService {

    private final Map<String, PricingStrategy> strategies = new LinkedHashMap<>();
    private volatile PricingStrategy current;

    public PricingService(List<PricingStrategy> available) {
        for (PricingStrategy strategy : available) {
            strategies.put(strategy.code(), strategy);
        }
        this.current = strategies.get(StandardPricing.CODE);
        if (this.current == null) {
            throw new IllegalStateException("Falta la estrategia de precio estándar");
        }
    }

    public BigDecimal priceOf(Product product) {
        return current.calculate(product);
    }

    public PricingStrategy current() {
        return current;
    }

    public List<PricingStrategy> available() {
        return List.copyOf(strategies.values());
    }

    public void select(String code) {
        PricingStrategy selected = code == null ? null : strategies.get(code.trim().toUpperCase());
        if (selected == null) {
            throw new IllegalArgumentException("Estrategia de precios no válida: " + code);
        }
        this.current = selected;
    }
}