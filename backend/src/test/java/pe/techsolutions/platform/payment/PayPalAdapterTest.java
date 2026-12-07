package pe.techsolutions.platform.payment;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.payment.external.PayPalClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayPalAdapterTest {

    private final PayPalAdapter adapter = new PayPalAdapter(new PayPalClient());

    @Test
    void apruebaElPagoConUnCorreoValido() {
        PaymentResult result = adapter.pay(new PaymentRequest(new BigDecimal("10.50"), "cliente@correo.com"));

        assertTrue(result.success());
        assertEquals("PAYPAL", result.gateway());
        assertNotNull(result.transactionId());
    }

    @Test
    void rechazaElPagoConUnCorreoInvalido() {
        PaymentResult result = adapter.pay(new PaymentRequest(new BigDecimal("10.50"), "no-es-un-correo"));

        assertFalse(result.success());
        assertNull(result.transactionId());
    }
}