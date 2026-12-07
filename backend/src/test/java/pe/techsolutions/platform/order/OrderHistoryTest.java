package pe.techsolutions.platform.order;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.common.ConflictException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderHistoryTest {

    private static final Instant NOW = Instant.parse("2026-11-29T15:00:00Z");

    private static class FakeCommand implements OrderCommand {
        private final boolean fails;
        int executed = 0;
        int reverted = 0;

        FakeCommand(boolean fails) {
            this.fails = fails;
        }

        @Override
        public String description() {
            return "Comando de prueba";
        }

        @Override
        public void execute() {
            if (fails) {
                throw new ConflictException("fallo simulado");
            }
            executed++;
        }

        @Override
        public void revertSideEffects() {
            reverted++;
        }
    }

    private final Order order = new Order(
            1L, List.of(new OrderItem(1L, "Mouse", new BigDecimal("100.00"), 1)), "Jorge", Instant.EPOCH);
    private final OrderHistory history = new OrderHistory(order);

    @Test
    void ejecutaYRegistraLosComandos() {
        history.run(new ApplyDiscountCommand(order, new BigDecimal("10")), "Ana", NOW);

        assertEquals(1, history.entries().size());
        assertEquals("EXECUTED", history.entries().get(0).type());
        assertTrue(history.canUndo());
        assertEquals(0, new BigDecimal("10").compareTo(order.getDiscountPercent()));
    }

    @Test
    void deshaceElUltimoComandoRestaurandoElMemento() {
        history.run(new ApplyDiscountCommand(order, new BigDecimal("10")), "Ana", NOW);

        history.undoLast("Ana", NOW);

        assertEquals(0, BigDecimal.ZERO.compareTo(order.getDiscountPercent()));
        assertEquals(2, history.entries().size());
        assertEquals("UNDONE", history.entries().get(1).type());
        assertFalse(history.canUndo());
    }

    @Test
    void deshaceEnOrdenInverso() {
        history.run(new ApplyDiscountCommand(order, new BigDecimal("10")), "Ana", NOW);
        history.run(new CancelOrderCommand(order), "Ana", NOW);

        history.undoLast("Ana", NOW);
        assertEquals(Order.Status.CREATED, order.getStatus());
        assertEquals(0, new BigDecimal("10").compareTo(order.getDiscountPercent()));

        history.undoLast("Ana", NOW);
        assertEquals(0, BigDecimal.ZERO.compareTo(order.getDiscountPercent()));
    }

    @Test
    void laCreacionQuedaEnElHistorialPeroNoSePuedeDeshacer() {
        history.recordCreation(new FakeCommand(false), "Ana", NOW);

        assertEquals(1, history.entries().size());
        assertFalse(history.canUndo());
        assertThrows(ConflictException.class, () -> history.undoLast("Ana", NOW));
    }

    @Test
    void revierteLosEfectosExternosAlDeshacer() {
        FakeCommand command = new FakeCommand(false);
        history.run(command, "Ana", NOW);
        assertEquals(1, command.executed);

        history.undoLast("Ana", NOW);

        assertEquals(1, command.reverted);
    }

    @Test
    void unComandoQueFallaNoQuedaRegistrado() {
        assertThrows(ConflictException.class, () -> history.run(new FakeCommand(true), "Ana", NOW));

        assertEquals(0, history.entries().size());
        assertFalse(history.canUndo());
    }
}