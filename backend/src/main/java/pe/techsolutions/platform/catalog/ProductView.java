package pe.techsolutions.platform.catalog;

import java.math.BigDecimal;

public record ProductView(
        long id,
        String name,
        String category,
        BigDecimal price,
        BigDecimal finalPrice,
        int stock,
        int minStock,
        boolean lowStock) {

    public static ProductView of(Product product, BigDecimal finalPrice) {
        return new ProductView(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                finalPrice,
                product.getStock(),
                product.getMinStock(),
                product.isLowStock());
    }
}