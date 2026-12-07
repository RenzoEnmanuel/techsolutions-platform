package pe.techsolutions.platform.order;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.auth.AccessGuard;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    public record CreateRequest(List<OrderLineRequest> items) {
    }

    public record DiscountRequest(BigDecimal percent) {
    }

    public record ProcessRequest(String gateway, String payer) {
    }

    private static final Role[] MANAGER_ROLES = {Role.ADMINISTRADOR, Role.GERENTE, Role.VENDEDOR};

    private final OrderService orderService;
    private final AccessGuard accessGuard;

    public OrderController(OrderService orderService, AccessGuard accessGuard) {
        this.orderService = orderService;
        this.accessGuard = accessGuard;
    }

    @GetMapping
    public List<OrderView> list(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        accessGuard.authenticated(authorization);
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    public OrderView get(
            @PathVariable long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        accessGuard.authenticated(authorization);
        return orderService.find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderView create(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody CreateRequest request) {
        User user = accessGuard.require(authorization, MANAGER_ROLES);
        return orderService.create(request.items(), user);
    }

    @PostMapping("/{id}/discount")
    public OrderView discount(
            @PathVariable long id,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody DiscountRequest request) {
        User user = accessGuard.require(authorization, MANAGER_ROLES);
        return orderService.applyDiscount(id, request.percent(), user);
    }

    @PostMapping("/{id}/process")
    public OrderView process(
            @PathVariable long id,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody ProcessRequest request) {
        User user = accessGuard.require(authorization, MANAGER_ROLES);
        return orderService.process(id, request.gateway(), request.payer(), user);
    }

    @PostMapping("/{id}/cancel")
    public OrderView cancel(
            @PathVariable long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = accessGuard.require(authorization, MANAGER_ROLES);
        return orderService.cancel(id, user);
    }

    @PostMapping("/{id}/undo")
    public OrderView undo(
            @PathVariable long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = accessGuard.require(authorization, MANAGER_ROLES);
        return orderService.undo(id, user);
    }
}