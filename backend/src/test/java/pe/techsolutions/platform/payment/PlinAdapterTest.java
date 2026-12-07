package pe.techsolutions.platform.payment;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.payment.external.PlinClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlinAdapterTest {

    private final PlinAdapter adapter = new PlinAdapter(new PlinClient());

    @Test
    void apruebaUnMontoDentroDelLimite() {
        PaymentResult result = adapter.pay(new PaymentRequest(new BigDecimal("1000.00"), "987654321"));

        assertTrue(result.success());
    }

    @Test
    void rechazaUnMontoQueSuperaElLimite() {
        PaymentResult result = adapter.pay(new PaymentRequest(new BigDecimal("1000.01"), "987654321"));

        assertFalse(result.success());
    }

    @Test
    void rechazaUnCelularInvalido() {
        PaymentResult result = adapter.pay(new PaymentRequest(new BigDecimal("50.00"), "abc"));

        assertFalse(result.success());
    }
}