package pe.techsolutions.platform.catalog;

import java.math.BigDecimal;

public final class Product {

    private final long id;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private int stock;
    private int minStock;

    public Product(long id, String name, String category, BigDecimal price, int stock, int minStock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        setStock(stock);
        setMinStock(minStock);
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.stock = stock;
    }

    public void setMinStock(int minStock) {
        if (minStock < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        this.minStock = minStock;
    }

    public boolean isLowStock() {
        return stock < minStock;
    }

    public boolean isOutOfStock() {
        return stock == 0;
    }
}