package pe.techsolutions.platform.order;

import org.springframework.stereotype.Service;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.common.NotFoundException;
import pe.techsolutions.platform.inventory.InventoryService;
import pe.techsolutions.platform.payment.PaymentService;
import pe.techsolutions.platform.pricing.PricingService;
import pe.techsolutions.platform.user.User;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final PricingService pricing;
    private final InventoryService inventory;
    private final PaymentService payments;
    private final Clock clock;
    private final Map<Long, OrderHistory> histories = new ConcurrentHashMap<>();

    public OrderService(OrderRepository orders, ProductRepository products, PricingService pricing,
                        InventoryService inventory, PaymentService payments, Clock clock) {
        this.orders = orders;
        this.products = products;
        this.pricing = pricing;
        this.inventory = inventory;
        this.payments = payments;
        this.clock = clock;
    }

    public synchronized OrderView create(List<OrderLineRequest> lines, User user) {
        CreateOrderCommand command =
                new CreateOrderCommand(orders, products, pricing, lines, user.fullName(), clock);
        command.execute();

        Order order = command.created();
        OrderHistory history = new OrderHistory(order);
        history.recordCreation(command, user.fullName(), Instant.now(clock));
        histories.put(order.getId(), history);
        return OrderView.of(order, history);
    }

    public synchronized OrderView applyDiscount(long orderId, BigDecimal percent, User user) {
        return run(orderId, user, order -> new ApplyDiscountCommand(order, percent));
    }

    public synchronized OrderView process(long orderId, String gateway, String payer, User user) {
        return run(orderId, user, order -> new ProcessOrderCommand(order, inventory, payments, gateway, payer));
    }

    public synchronized OrderView cancel(long orderId, User user) {
        return run(orderId, user, CancelOrderCommand::new);
    }

    public synchronized OrderView undo(long orderId, User user) {
        Order order = findOrder(orderId);
        OrderHistory history = historyOf(orderId);
        history.undoLast(user.fullName(), Instant.now(clock));
        return OrderView.of(order, history);
    }

    public List<OrderView> findAll() {
        return orders.findAll().stream()
                .map(order -> OrderView.of(order, historyOf(order.getId())))
                .toList();
    }

    public OrderView find(long orderId) {
        return OrderView.of(findOrder(orderId), historyOf(orderId));
    }

    private OrderView run(long orderId, User user, Function<Order, OrderCommand> commandFactory) {
        Order order = findOrder(orderId);
        OrderHistory history = historyOf(orderId);
        history.run(commandFactory.apply(order), user.fullName(), Instant.now(clock));
        return OrderView.of(order, history);
    }

    private Order findOrder(long orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado: " + orderId));
    }

    private OrderHistory historyOf(long orderId) {
        OrderHistory history = histories.get(orderId);
        if (history == null) {
            throw new NotFoundException("Pedido no encontrado: " + orderId);
        }
        return history;
    }
}