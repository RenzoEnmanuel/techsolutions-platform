package pe.techsolutions.platform.order;

import pe.techsolutions.platform.catalog.Product;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.common.NotFoundException;
import pe.techsolutions.platform.pricing.PricingService;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class CreateOrderCommand implements OrderCommand {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final PricingService pricing;
    private final List<OrderLineRequest> lines;
    private final String createdBy;
    private final Clock clock;
    private Order created;

    CreateOrderCommand(OrderRepository orders, ProductRepository products, PricingService pricing,
                       List<OrderLineRequest> lines, String createdBy, Clock clock) {
        this.orders = orders;
        this.products = products;
        this.pricing = pricing;
        this.lines = lines;
        this.createdBy = createdBy;
        this.clock = clock;
    }

    @Override
    public String description() {
        return "Pedido creado";
    }

    @Override
    public void execute() {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto");
        }

        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (OrderLineRequest line : lines) {
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
            }
            quantities.merge(line.productId(), line.quantity(), Integer::sum);
        }

        Order order = new Order(orders.nextId(), createdBy, Instant.now(clock));
        quantities.forEach((productId, quantity) -> {
            Product product = products.findById(productId)
                    .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + productId));
            order.addItem(product.getId(), product.getName(), pricing.priceOf(product), quantity);
        });

        created = orders.save(order);
    }

    Order created() {
        return created;
    }
}
