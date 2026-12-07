package pe.techsolutions.platform.payment.external;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class YapeClient {

    public static final long MAX_AMOUNT_IN_CENTS = 50_000;

    public record YapeReceipt(String operationCode, boolean approved) {
    }

    public YapeReceipt sendPayment(String phoneNumber, long amountInCents, String note) {
        boolean validPhone = phoneNumber != null && phoneNumber.matches("9\\d{8}");
        boolean approved = validPhone && amountInCents > 0 && amountInCents <= MAX_AMOUNT_IN_CENTS;
        return new YapeReceipt("YP-" + randomId(), approved);
    }

    private static String randomId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}