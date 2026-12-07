package pe.techsolutions.platform.catalog;

public record ProductFilter(String search, String category) {

    public static ProductFilter none() {
        return new ProductFilter(null, null);
    }

    public boolean matches(Product product) {
        return matchesSearch(product) && matchesCategory(product);
    }

    private boolean matchesSearch(Product product) {
        if (search == null || search.isBlank()) {
            return true;
        }
        return product.getName().toLowerCase().contains(search.trim().toLowerCase());
    }

    private boolean matchesCategory(Product product) {
        if (category == null || category.isBlank()) {
            return true;
        }
        return product.getCategory().equalsIgnoreCase(category.trim());
    }
}