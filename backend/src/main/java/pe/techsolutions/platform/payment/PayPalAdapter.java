package pe.techsolutions.platform.payment;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.payment.external.PayPalClient;
import pe.techsolutions.platform.payment.external.PayPalClient.PayPalOrder;

import java.math.RoundingMode;

@Component
@Order(1)
public class PayPalAdapter implements PaymentGateway {

    public static final String CODE = "PAYPAL";
    private static final String CURRENCY = "PEN";

    private final PayPalClient client;

    public PayPalAdapter(PayPalClient client) {
        this.client = client;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String label() {
        return "PayPal";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        String amount = request.amount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        PayPalOrder order = client.createOrder(CURRENCY, amount, request.payer());

        if ("COMPLETED".equals(order.status())) {
            return PaymentResult.approved(CODE, order.id());
        }
        return PaymentResult.declined(CODE, "PayPal rechazó el pago. Verifica el correo del cliente.");
    }
}