package pe.techsolutions.platform.order;

import pe.techsolutions.platform.common.ConflictException;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class OrderHistory {

    /** Una línea del historial visible. El tipo es EXECUTED (ejecutada) o UNDONE (deshecha). */
    public record Entry(String description, String type, String performedBy, Instant performedAt) {
    }

    private record Executed(OrderCommand command, Order.Memento before) {
    }

    private final Order order;
    private final Deque<Executed> undoStack = new ArrayDeque<>();
    private final List<Entry> log = new ArrayList<>();

    public OrderHistory(Order order) {
        this.order = order;
    }

    /** La creación queda en el historial, pero no se puede deshacer. */
    public void recordCreation(OrderCommand creation, String user, Instant at) {
        log.add(new Entry(creation.description(), "EXECUTED", user, at));
    }

    public void run(OrderCommand command, String user, Instant at) {
        Order.Memento before = order.save();
        command.execute();
        undoStack.push(new Executed(command, before));
        log.add(new Entry(command.description(), "EXECUTED", user, at));
    }

    public void undoLast(String user, Instant at) {
        Executed last = undoStack.peek();
        if (last == null) {
            throw new ConflictException("No hay acciones para deshacer");
        }
        last.command().revertSideEffects();
        order.restore(last.before());
        undoStack.pop();
        log.add(new Entry(last.command().description(), "UNDONE", user, at));
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public List<Entry> entries() {
        return List.copyOf(log);
    }
}