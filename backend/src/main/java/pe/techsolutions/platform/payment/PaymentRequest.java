package pe.techsolutions.platform.payment;

import java.math.BigDecimal;

public record PaymentRequest(BigDecimal amount, String payer) {
}