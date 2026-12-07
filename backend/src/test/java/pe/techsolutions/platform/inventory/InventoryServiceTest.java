package pe.techsolutions.platform.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.common.NotFoundException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryServiceTest {

    private static class RecordingObserver implements StockObserver {
        final List<Product> received = new ArrayList<>();

        @Override
        public void onLowStock(Product product) {
            received.add(product);
        }
    }

    // El producto 1 (Laptop 14 pulgadas 8GB) arranca con stock 9 y mínimo 3.
    private InventoryService service;
    private RecordingObserver observer;

    @BeforeEach
    void setUp() {
        service = new InventoryService(new ProductRepository(), List.of());
        observer = new RecordingObserver();
        service.attach(observer);
    }

    @Test
    void avisaCuandoElStockCaePorDebajoDelMinimo() {
        service.updateStock(1L, 2);

        assertEquals(1, observer.received.size());
        assertEquals(1L, observer.received.get(0).getId());
    }

    @Test
    void noAvisaSiElStockSigueSobreElMinimo() {
        service.updateStock(1L, 5);

        assertEquals(0, observer.received.size());
    }

    @Test
    void noAvisaSiElStockIgualaElMinimo() {
        service.updateStock(1L, 3);

        assertEquals(0, observer.received.size());
    }

    @Test
    void noAvisaDeNuevoSiElProductoYaEstabaEnStockBajo() {
        service.updateStock(1L, 2);
        service.updateStock(1L, 1);

        assertEquals(1, observer.received.size());
    }

    @Test
    void avisaOtraVezSiSeRepusoYVuelveACaer() {
        service.updateStock(1L, 2);
        service.updateStock(1L, 10);
        service.updateStock(1L, 1);

        assertEquals(2, observer.received.size());
    }

    @Test
    void avisaCuandoSeSubeElMinimoPorEncimaDelStock() {
        service.updateMinStock(1L, 12);

        assertEquals(1, observer.received.size());
    }

    @Test
    void noAvisaSiElNuevoMinimoNoDejaElProductoEnStockBajo() {
        service.updateMinStock(1L, 5);

        assertEquals(0, observer.received.size());
    }

    @Test
    void rechazaStockNegativoYNoAvisa() {
        assertThrows(IllegalArgumentException.class, () -> service.updateStock(1L, -1));

        assertEquals(0, observer.received.size());
    }

    @Test
    void lanzaExcepcionSiElProductoNoExiste() {
        assertThrows(NotFoundException.class, () -> service.updateStock(999L, 5));
    }

    @Test
    void unObservadorDesuscritoYaNoRecibeAvisos() {
        service.detach(observer);

        service.updateStock(1L, 2);

        assertEquals(0, observer.received.size());
    }

    @Test
    void unObservadorQueFallaNoImpideAvisarALosDemas() {
        RecordingObserver healthy = new RecordingObserver();
        InventoryService local = new InventoryService(new ProductRepository(), List.of());
        local.attach(product -> {
            throw new IllegalStateException("fallo simulado");
        });
        local.attach(healthy);

        local.updateStock(1L, 2);

        assertEquals(1, healthy.received.size());
    }

    @Test
    void avisaCuandoUnProductoYaEnStockBajoSeAgotaPorCompleto() {
        service.updateStock(1L, 2);
        service.updateStock(1L, 0);

        assertEquals(2, observer.received.size());
    }

}