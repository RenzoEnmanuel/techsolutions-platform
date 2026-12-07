package pe.techsolutions.platform.inventory;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.catalog.Product;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    public record StockRequest(Integer stock) {
    }

    public record MinStockRequest(Integer minStock) {
    }

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<Product> list() {
        return inventoryService.findAll();
    }

    @PutMapping("/{productId}/stock")
    public Product updateStock(@PathVariable long productId, @RequestBody StockRequest request) {
        return inventoryService.updateStock(productId, required(request.stock(), "stock"));
    }

    @PutMapping("/{productId}/min-stock")
    public Product updateMinStock(@PathVariable long productId, @RequestBody MinStockRequest request) {
        return inventoryService.updateMinStock(productId, required(request.minStock(), "minStock"));
    }

    private static int required(Integer value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Debe indicar el valor de " + field);
        }
        return value;
    }
}