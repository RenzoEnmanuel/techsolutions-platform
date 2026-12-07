package pe.techsolutions.platform.order;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public long nextId() {
        return sequence.incrementAndGet();
    }

    public synchronized Order save(Order order) {
        orders.put(order.getId(), order);
        return order;
    }

    public synchronized Optional<Order> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public synchronized List<Order> findAll() {
        List<Order> result = new ArrayList<>(orders.values());
        Collections.reverse(result);
        return result;
    }
}