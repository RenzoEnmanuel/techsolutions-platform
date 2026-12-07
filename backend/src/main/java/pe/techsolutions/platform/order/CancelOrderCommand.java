package pe.techsolutions.platform.order;

class CancelOrderCommand implements OrderCommand {

    private final Order order;

    CancelOrderCommand(Order order) {
        this.order = order;
    }

    @Override
    public String description() {
        return "Pedido cancelado";
    }

    @Override
    public void execute() {
        order.cancel();
    }
}