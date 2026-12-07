package pe.techsolutions.platform.payment;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.common.ConflictException;
import pe.techsolutions.platform.payment.external.PayPalClient;
import pe.techsolutions.platform.payment.external.PlinClient;
import pe.techsolutions.platform.payment.external.YapeClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentServiceTest {

    private final PaymentService service = new PaymentService(List.of(
            new PayPalAdapter(new PayPalClient()),
            new YapeAdapter(new YapeClient()),
            new PlinAdapter(new PlinClient())));

    private PaymentRequest paypalRequest() {
        return new PaymentRequest(new BigDecimal("20.00"), "cliente@correo.com");
    }

    @Test
    void listaLasTresPasarelasHabilitadasPorDefecto() {
        assertEquals(3, service.gateways().size());
        assertTrue(service.gateways().stream().allMatch(GatewayStatus::enabled));
    }

    @Test
    void pagaConLaPasarelaElegidaSinImportarMayusculas() {
        PaymentResult result = service.pay("yape", new PaymentRequest(new BigDecimal("50.00"), "987654321"));

        assertTrue(result.success());
        assertEquals("YAPE", result.gateway());
    }

    @Test
    void noPermitePagarConUnaPasarelaDeshabilitada() {
        service.setEnabled("PAYPAL", false);

        assertThrows(ConflictException.class, () -> service.pay("PAYPAL", paypalRequest()));
    }

    @Test
    void permitePagarDespuesDeVolverAHabilitarla() {
        service.setEnabled("PAYPAL", false);
        service.setEnabled("PAYPAL", true);

        assertTrue(service.pay("PAYPAL", paypalRequest()).success());
    }

    @Test
    void rechazaUnaPasarelaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> service.pay("BITCOIN", paypalRequest()));
    }

    @Test
    void rechazaUnMontoCeroONegativo() {
        PaymentRequest request = new PaymentRequest(BigDecimal.ZERO, "987654321");

        assertThrows(IllegalArgumentException.class, () -> service.pay("YAPE", request));
    }

    @Test
    void rechazaUnClienteSinContacto() {
        PaymentRequest request = new PaymentRequest(new BigDecimal("50.00"), "  ");

        assertThrows(IllegalArgumentException.class, () -> service.pay("YAPE", request));
    }
}