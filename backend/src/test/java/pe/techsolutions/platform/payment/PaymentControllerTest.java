package pe.techsolutions.platform.payment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pe.techsolutions.platform.auth.AuthService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private AuthService authService;

    @AfterEach
    void habilitarTodasLasPasarelas() {
        paymentService.gateways().forEach(gateway -> paymentService.setEnabled(gateway.code(), true));
    }

    private String bearer(String username) {
        return "Bearer " + authService.login(username, username + "123").token();
    }

    @Test
    void listaLasPasarelas() throws Exception {
        mockMvc.perform(get("/api/payments/gateways"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].code").value("PAYPAL"));
    }

    @Test
    void permiteDeshabilitarUnaPasarelaYBloqueaSusPagos() throws Exception {
        mockMvc.perform(put("/api/payments/gateways/PAYPAL")
                        .header("Authorization", bearer("admin"))
                        .contentType("application/json")
                        .content("{\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(post("/api/payments")
                        .contentType("application/json")
                        .content("{\"gateway\":\"PAYPAL\",\"amount\":20.00,\"payer\":\"cliente@correo.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void soloElAdministradorPuedeCambiarPasarelas() throws Exception {
        mockMvc.perform(put("/api/payments/gateways/PAYPAL")
                        .header("Authorization", bearer("vendedor"))
                        .contentType("application/json")
                        .content("{\"enabled\":false}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void procesaUnPagoConYape() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType("application/json")
                        .content("{\"gateway\":\"YAPE\",\"amount\":50.00,\"payer\":\"987654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.gateway").value("YAPE"));
    }

    @Test
    void informaCuandoLaPasarelaRechazaElPago() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType("application/json")
                        .content("{\"gateway\":\"YAPE\",\"amount\":50.00,\"payer\":\"123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void rechazaUnaPasarelaInexistente() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType("application/json")
                        .content("{\"gateway\":\"BITCOIN\",\"amount\":50.00,\"payer\":\"987654321\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}