package pe.techsolutions.platform.catalog;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductCatalogTest {

    private final ProductCatalog catalog = new ProductCatalog(new ProductRepository().findAll());

    private List<Product> collect(Iterator<Product> iterator) {
        List<Product> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);
        return result;
    }

    @Test
    void recorreTodosLosProductosSinFiltro() {
        List<Product> recorridos = new ArrayList<>();
        for (Product product : catalog) {
            recorridos.add(product);
        }
        assertEquals(12, recorridos.size());
    }

    @Test
    void filtraPorCategoria() {
        List<Product> result = collect(catalog.iterator(new ProductFilter(null, "Audio")));
        assertEquals(3, result.size());
    }

    @Test
    void filtraPorTextoSinImportarMayusculas() {
        List<Product> result = collect(catalog.iterator(new ProductFilter("LAPTOP", null)));
        assertEquals(2, result.size());
    }

    @Test
    void combinaTextoYCategoria() {
        List<Product> result = collect(catalog.iterator(new ProductFilter("usb", "Accesorios")));
        assertEquals(2, result.size());
    }

    @Test
    void hasNextRepetidoNoSaltaElementos() {
        Iterator<Product> iterator = catalog.iterator();
        iterator.hasNext();
        iterator.hasNext();
        assertEquals("Laptop 14 pulgadas 8GB", iterator.next().getName());
    }

    @Test
    void lanzaExcepcionCuandoYaNoHayElementos() {
        Iterator<Product> iterator = catalog.iterator(new ProductFilter("no existe", null));
        assertThrows(java.util.NoSuchElementException.class, iterator::next);
    }

    @Test
    void elIteradorNoPermiteEliminarProductos() {
        Iterator<Product> iterator = catalog.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }
}