package pe.techsolutions.platform.catalog;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ProductRepository {

    private final Map<Long, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        add(1, "Laptop 14 pulgadas 8GB", "Computación", "1899.00", 9, 3);
        add(2, "Laptop 15 pulgadas 16GB", "Computación", "2799.00", 5, 2);
        add(3, "Monitor 24 pulgadas Full HD", "Computación", "549.00", 12, 4);
        add(4, "Mouse inalámbrico", "Periféricos", "49.90", 40, 10);
        add(5, "Teclado mecánico", "Periféricos", "189.00", 18, 6);
        add(6, "Webcam Full HD", "Periféricos", "129.00", 14, 5);
        add(7, "Audífonos Bluetooth", "Audio", "159.00", 22, 8);
        add(8, "Parlante portátil", "Audio", "119.00", 16, 6);
        add(9, "Micrófono USB", "Audio", "169.00", 8, 3);
        add(10, "Cable HDMI 2 metros", "Accesorios", "24.90", 60, 15);
        add(11, "Memoria USB 64GB", "Accesorios", "29.90", 50, 15);
        add(12, "Hub USB-C 7 en 1", "Accesorios", "89.90", 25, 8);
    }

    private void add(long id, String name, String category, String price, int stock, int minStock) {
        products.put(id, new Product(id, name, category, new BigDecimal(price), stock, minStock));
    }

    public synchronized List<Product> findAll() {
        return List.copyOf(products.values());
    }

    public synchronized Optional<Product> findById(long id) {
        return Optional.ofNullable(products.get(id));
    }

    public synchronized Product save(Product product) {
        products.put(product.getId(), product);
        return product;
    }
}