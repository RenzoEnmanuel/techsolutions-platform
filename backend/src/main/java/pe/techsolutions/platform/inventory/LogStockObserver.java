package pe.techsolutions.platform.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.catalog.Product;

@Component
public class LogStockObserver implements StockObserver {

    private static final Logger log = LoggerFactory.getLogger(LogStockObserver.class);

    @Override
    public void onLowStock(Product product) {
        if (product.isOutOfStock()) {
            log.warn("ALERTA SIN STOCK: {} (mínimo {})", product.getName(), product.getMinStock());
        return;
}
        log.warn("ALERTA DE STOCK BAJO: {} (stock {}, mínimo {})",
                product.getName(), product.getStock(), product.getMinStock());
    }
}