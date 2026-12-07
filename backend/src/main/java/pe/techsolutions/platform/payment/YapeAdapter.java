package pe.techsolutions.platform.payment;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.techsolutions.platform.payment.external.YapeClient;
import pe.techsolutions.platform.payment.external.YapeClient.YapeReceipt;

import java.math.RoundingMode;

@Component
@Order(2)
public class YapeAdapter implements PaymentGateway {

    public static final String CODE = "YAPE";

    private final YapeClient client;

    public YapeAdapter(YapeClient client) {
        this.client = client;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String label() {
        return "Yape";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        long cents = request.amount().movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        YapeReceipt receipt = client.sendPayment(request.payer(), cents, "Pago TechSolutions");

        if (receipt.approved()) {
            return PaymentResult.approved(CODE, receipt.operationCode());
        }
        return PaymentResult.declined(CODE,
                "Yape rechazó la operación. Revisa el celular del cliente y el límite por operación.");
    }
}