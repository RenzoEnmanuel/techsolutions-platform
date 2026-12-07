package pe.techsolutions.platform.pricing;

import pe.techsolutions.platform.catalog.Product;

import java.math.BigDecimal;

public interface PricingStrategy {

    String code();

    String label();

    String description();

    BigDecimal calculate(Product product);
}