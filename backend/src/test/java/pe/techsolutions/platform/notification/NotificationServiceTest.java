package pe.techsolutions.platform.notification;

import org.junit.jupiter.api.Test;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationServiceTest {

    private final NotificationService service = new NotificationService(Clock.systemUTC());
    private final User gerente = new User(2, "gerente", "Jogeiber Eduardo Cardona Useche", Role.GERENTE);
    private final User compras = new User(4, "compras", "Oscar Luis Osorio Dextre", Role.COMPRAS);

    @Test
    void devuelveLasNotificacionesMasRecientesPrimero() {
        service.send(gerente, "Primera");
        service.send(gerente, "Segunda");

        assertEquals("Segunda", service.findByUser(gerente.id()).get(0).message());
    }

    @Test
    void separaLasNotificacionesPorUsuario() {
        service.send(gerente, "Solo para el gerente");

        assertEquals(1, service.findByUser(gerente.id()).size());
        assertEquals(0, service.findByUser(compras.id()).size());
    }
}