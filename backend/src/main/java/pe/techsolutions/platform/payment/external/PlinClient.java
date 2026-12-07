package pe.techsolutions.platform.payment.external;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class PlinClient {

    public static final BigDecimal MONTO_MAXIMO = new BigDecimal("1000.00");

    public record PlinReply(int codigo, String mensaje, String referencia) {
    }

    public PlinReply transferir(String celular, BigDecimal monto) {
        if (celular == null || !celular.matches("9\\d{8}")) {
            return new PlinReply(1, "Celular no válido", null);
        }
        if (monto.compareTo(MONTO_MAXIMO) > 0) {
            return new PlinReply(2, "El monto excede el límite", null);
        }
        return new PlinReply(0, "OK", "PL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
}