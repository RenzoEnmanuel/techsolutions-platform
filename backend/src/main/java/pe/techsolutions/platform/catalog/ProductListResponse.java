package pe.techsolutions.platform.catalog;

import java.util.List;

public record ProductListResponse(
        List<ProductView> items,
        int page,
        int size,
        int totalItems,
        int totalPages,
        String pricingStrategy) {
}