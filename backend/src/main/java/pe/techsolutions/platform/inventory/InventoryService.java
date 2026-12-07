package pe.techsolutions.platform.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.common.NotFoundException;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final ProductRepository products;
    private final List<StockObserver> observers = new CopyOnWriteArrayList<>();

    public InventoryService(ProductRepository products, List<StockObserver> initialObservers) {
        this.products = products;
        initialObservers.forEach(this::attach);
    }

    public void attach(StockObserver observer) {
        observers.add(observer);
    }

    public void detach(StockObserver observer) {
        observers.remove(observer);
    }

    public List<Product> findAll() {
        return products.findAll();
    }

    public synchronized int stockOf(long productId) {
        return find(productId).getStock();
    }

    public synchronized Product updateStock(long productId, int stock) {
        Product product = find(productId);
        boolean wasLow = product.isLowStock();
        boolean wasOut = product.isOutOfStock();
        product.setStock(stock);
        notifyIfWorse(product, wasLow, wasOut);
        return product;
    }

    public synchronized Product adjustStock(long productId, int delta) {
        Product product = find(productId);
        return updateStock(productId, product.getStock() + delta);
    }

    public synchronized Product updateMinStock(long productId, int minStock) {
        Product product = find(productId);
        boolean wasLow = product.isLowStock();
        boolean wasOut = product.isOutOfStock();
        product.setMinStock(minStock);
        notifyIfWorse(product, wasLow, wasOut);
        return product;
    }

    private Product find(long productId) {
        return products.findById(productId)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + productId));
    }

    private void notifyIfWorse(Product product, boolean wasLow, boolean wasOut) {
        boolean becameLow = !wasLow && product.isLowStock();
        boolean becameOut = !wasOut && product.isOutOfStock();
        if (!becameLow && !becameOut) {
        return;
    }
    for (StockObserver observer : observers) {
        try {
            observer.onLowStock(product);
        } catch (RuntimeException ex) {
            log.error("Falló el observador {}: {}", observer.getClass().getSimpleName(), ex.getMessage());
        }
    }
}
}