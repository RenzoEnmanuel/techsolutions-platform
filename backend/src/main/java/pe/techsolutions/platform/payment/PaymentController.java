package pe.techsolutions.platform.payment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.auth.AccessGuard;
import pe.techsolutions.platform.user.Role;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    public record PayRequest(String gateway, BigDecimal amount, String payer) {
    }

    public record EnabledRequest(Boolean enabled) {
    }

    private final PaymentService paymentService;
    private final AccessGuard accessGuard;

    public PaymentController(PaymentService paymentService, AccessGuard accessGuard) {
        this.paymentService = paymentService;
        this.accessGuard = accessGuard;
    }

    @GetMapping("/gateways")
    public List<GatewayStatus> gateways() {
        return paymentService.gateways();
    }

    @PutMapping("/gateways/{code}")
    public GatewayStatus setEnabled(
            @PathVariable String code,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody EnabledRequest request) {
        accessGuard.require(authorization, Role.ADMINISTRADOR);
        if (request.enabled() == null) {
            throw new IllegalArgumentException("Debe indicar si la pasarela está habilitada");
        }
        return paymentService.setEnabled(code, request.enabled());
    }

    @PostMapping
    public PaymentResult pay(@RequestBody PayRequest request) {
        return paymentService.pay(request.gateway(), new PaymentRequest(request.amount(), request.payer()));
    }
}