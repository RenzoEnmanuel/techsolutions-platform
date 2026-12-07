package pe.techsolutions.platform.payment;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.payment.external.PlinClient;
import pe.techsolutions.platform.payment.external.PlinClient.PlinReply;

import java.math.RoundingMode;

@Component
@Order(3)
public class PlinAdapter implements PaymentGateway {

    public static final String CODE = "PLIN";

    private final PlinClient client;

    public PlinAdapter(PlinClient client) {
        this.client = client;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String label() {
        return "Plin";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        PlinReply reply = client.transferir(request.payer(), request.amount().setScale(2, RoundingMode.HALF_UP));

        if (reply.codigo() == 0) {
            return PaymentResult.approved(CODE, reply.referencia());
        }
        return PaymentResult.declined(CODE, "Plin rechazó la operación: " + reply.mensaje() + ".");
    }
}