package pe.techsolutions.platform.order;

import pe.techsolutions.platform.common.ConflictException;
import pe.techsolutions.platform.inventory.InventoryService;
import pe.techsolutions.platform.payment.PaymentRequest;
import pe.techsolutions.platform.payment.PaymentResult;
import pe.techsolutions.platform.payment.PaymentService;

class ProcessOrderCommand implements OrderCommand {

    private final Order order;
    private final InventoryService inventory;
    private final PaymentService payments;
    private final String gateway;
    private final String payer;

    ProcessOrderCommand(Order order, InventoryService inventory, PaymentService payments,
                        String gateway, String payer) {
        this.order = order;
        this.inventory = inventory;
        this.payments = payments;
        this.gateway = gateway;
        this.payer = payer;
    }

    @Override
    public String description() {
        return "Pedido procesado y pagado";
    }

    @Override
    public void execute() {
        order.ensureEditable();

        for (OrderItem item : order.getItems()) {
            int available = inventory.stockOf(item.productId());
            if (available < item.quantity()) {
                String reason = available == 0
                    ? "Sin stock para " + item.productName()
                    : "Stock insuficiente para " + item.productName() + " (disponible: " + available + ")";
                throw new ConflictException(reason);
            }
        }

        PaymentResult result = payments.pay(gateway, new PaymentRequest(order.getTotal(), payer));
        if (!result.success()) {
            throw new ConflictException("El pago fue rechazado: " + result.message());
        }

        for (OrderItem item : order.getItems()) {
            inventory.adjustStock(item.productId(), -item.quantity());
        }
        order.markProcessed(result.gateway(), result.transactionId());
    }

    @Override
    public void revertSideEffects() {
        // Devuelve las unidades al inventario. El reembolso del pago está simulado:
        // en un sistema real se le pediría a la pasarela.
        for (OrderItem item : order.getItems()) {
            inventory.adjustStock(item.productId(), item.quantity());
        }
    }
}