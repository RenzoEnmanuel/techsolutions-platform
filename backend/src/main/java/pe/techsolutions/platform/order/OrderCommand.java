package pe.techsolutions.platform.order;

public interface OrderCommand {

    String description();

    void execute();

    /** Deshace los efectos externos al pedido (por ejemplo, el stock). El estado del pedido lo restaura el Memento. */
    default void revertSideEffects() {
    }
}