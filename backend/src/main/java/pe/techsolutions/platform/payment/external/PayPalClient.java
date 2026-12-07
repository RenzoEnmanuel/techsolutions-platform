package pe.techsolutions.platform.payment.external;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PayPalClient {

    public record PayPalOrder(String id, String status) {
    }

    /** El monto va como texto con dos decimales, por ejemplo "10.50". */
    public PayPalOrder createOrder(String currencyCode, String amountValue, String payerEmail) {
        boolean validEmail = payerEmail != null && payerEmail.contains("@");
        String status = validEmail ? "COMPLETED" : "DECLINED";
        return new PayPalOrder("PP-" + randomId(), status);
    }

    private static String randomId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}