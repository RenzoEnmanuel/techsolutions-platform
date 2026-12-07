package pe.techsolutions.platform.inventory;

import pe.techsolutions.platform.catalog.Product;

public interface StockObserver {

    void onLowStock(Product product);
}