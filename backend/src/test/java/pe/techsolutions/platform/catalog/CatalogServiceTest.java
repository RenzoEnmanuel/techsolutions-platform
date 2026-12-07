package pe.techsolutions.platform.catalog;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CatalogServiceTest {

    private final CatalogService service = new CatalogService(new ProductRepository());

    @Test
    void primeraPaginaTraeLosPrimerosCincoProductos() {
        ProductPage page = service.search(ProductFilter.none(), 1, 5);

        assertEquals(5, page.items().size());
        assertEquals(12, page.totalItems());
        assertEquals(3, page.totalPages());
    }

    @Test
    void ultimaPaginaTraeLosProductosRestantes() {
        ProductPage page = service.search(ProductFilter.none(), 3, 5);

        assertEquals(2, page.items().size());
    }

    @Test
    void laPaginacionRespetaLosFiltros() {
        ProductPage page = service.search(new ProductFilter(null, "Audio"), 1, 2);

        assertEquals(2, page.items().size());
        assertEquals(3, page.totalItems());
        assertEquals(2, page.totalPages());
    }

    @Test
    void unaPaginaFueraDeRangoDevuelveListaVacia() {
        ProductPage page = service.search(ProductFilter.none(), 10, 5);

        assertEquals(0, page.items().size());
    }

    @Test
    void rechazaPaginaMenorAUno() {
        assertThrows(IllegalArgumentException.class,
                () -> service.search(ProductFilter.none(), 0, 5));
    }

    @Test
    void rechazaTamanoDePaginaInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> service.search(ProductFilter.none(), 1, 0));
    }

    @Test
    void devuelveLasCategoriasOrdenadas() {
        assertEquals(List.of("Accesorios", "Audio", "Computación", "Periféricos"), service.categories());
    }
}