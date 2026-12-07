package pe.techsolutions.platform.payment;

import org.springframework.stereotype.Service;
import pe.techsolutions.platform.common.ConflictException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentService {

    private final Map<String, PaymentGateway> gateways = new LinkedHashMap<>();
    private final Map<String, Boolean> enabled = new ConcurrentHashMap<>();

    public PaymentService(List<PaymentGateway> available) {
        for (PaymentGateway gateway : available) {
            gateways.put(gateway.code(), gateway);
            enabled.put(gateway.code(), true);
        }
    }

    public List<GatewayStatus> gateways() {
        return gateways.values().stream()
                .map(gateway -> new GatewayStatus(gateway.code(), gateway.label(), enabled.get(gateway.code())))
                .toList();
    }

    public GatewayStatus setEnabled(String code, boolean value) {
        PaymentGateway gateway = find(code);
        enabled.put(gateway.code(), value);
        return new GatewayStatus(gateway.code(), gateway.label(), value);
    }

    public PaymentResult pay(String code, PaymentRequest request) {
        PaymentGateway gateway = find(code);

        if (!enabled.get(gateway.code())) {
            throw new ConflictException("La pasarela " + gateway.label() + " está deshabilitada");
        }
        if (request == null || request.amount() == null || request.amount().signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        if (request.payer() == null || request.payer().isBlank()) {
            throw new IllegalArgumentException("Debe indicar el correo o celular del cliente");
        }
        return gateway.pay(request);
    }

    private PaymentGateway find(String code) {
        PaymentGateway gateway = code == null ? null : gateways.get(code.trim().toUpperCase());
        if (gateway == null) {
            throw new IllegalArgumentException("Pasarela de pago no válida: " + code);
        }
        return gateway;
    }
}