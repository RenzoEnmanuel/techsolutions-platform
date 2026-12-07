package pe.techsolutions.platform.catalog;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    private Product newProduct(int stock, int minStock) {
        return new Product(1L, "Café orgánico 250g", "Alimentos", new BigDecimal("24.90"), stock, minStock);
    }

    @Test
    void estaEnStockBajoCuandoElStockEsMenorAlMinimo() {
        assertTrue(newProduct(5, 8).isLowStock());
    }

    @Test
    void noEstaEnStockBajoCuandoElStockIgualaElMinimo() {
        assertFalse(newProduct(8, 8).isLowStock());
    }

    @Test
    void noPermiteStockNegativo() {
        Product product = newProduct(10, 5);
        assertThrows(IllegalArgumentException.class, () -> product.setStock(-1));
    }

    @Test
    void permiteConfigurarElMinimoPorProducto() {
        Product product = newProduct(10, 5);
        product.setMinStock(12);
        assertTrue(product.isLowStock());
    }
}