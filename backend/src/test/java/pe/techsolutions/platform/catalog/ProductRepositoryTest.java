package pe.techsolutions.platform.catalog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRepositoryTest {

    private final ProductRepository repository = new ProductRepository();

    @Test
    void cargaLosProductosDeDemostracion() {
        assertEquals(12, repository.findAll().size());
    }

    @Test
    void buscaUnProductoPorId() {
        assertEquals("Laptop 14 pulgadas 8GB", repository.findById(1L).orElseThrow().getName());
    }

    @Test
    void devuelveVacioSiElProductoNoExiste() {
        assertTrue(repository.findById(999L).isEmpty());
    }

    @Test
    void laListaDevueltaNoSePuedeModificar() {
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().add(null));
    }
}