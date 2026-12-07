package pe.techsolutions.platform.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pe.techsolutions.platform.auth.AuthService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PricingService pricingService;

    @Autowired
    private AuthService authService;

    @BeforeEach
    void restablecerEstrategia() {
        pricingService.select("STANDARD");
    }

    private String bearer(String username) {
        return "Bearer " + authService.login(username, username + "123").token();
    }

    @Test
    void devuelveLaEstrategiaActualYLasDisponibles() throws Exception {
        mockMvc.perform(get("/api/pricing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current.code").value("STANDARD"))
                .andExpect(jsonPath("$.available.length()").value(3));
    }

    @Test
    void permiteCambiarLaEstrategiaComoAdministrador() throws Exception {
        mockMvc.perform(put("/api/pricing")
                        .header("Authorization", bearer("admin"))
                        .contentType("application/json")
                        .content("{\"strategy\":\"DISCOUNT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current.code").value("DISCOUNT"));
    }

    @Test
    void rechazaUnaEstrategiaInexistente() throws Exception {
        mockMvc.perform(put("/api/pricing")
                        .header("Authorization", bearer("admin"))
                        .contentType("application/json")
                        .content("{\"strategy\":\"OTRA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void soloElAdministradorPuedeCambiarLaEstrategia() throws Exception {
        mockMvc.perform(put("/api/pricing")
                        .header("Authorization", bearer("gerente"))
                        .contentType("application/json")
                        .content("{\"strategy\":\"DISCOUNT\"}"))
                .andExpect(status().isForbidden());

        assertEquals("STANDARD", pricingService.current().code());
    }

    @Test
    void exigeIniciarSesionParaCambiarLaEstrategia() throws Exception {
        mockMvc.perform(put("/api/pricing")
                        .contentType("application/json")
                        .content("{\"strategy\":\"DISCOUNT\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elCatalogoAplicaLaEstrategiaSeleccionada() throws Exception {
        pricingService.select("DISCOUNT");

        mockMvc.perform(get("/api/products").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].price").value(1899.0))
                .andExpect(jsonPath("$.items[0].finalPrice").value(1709.1));
    }
}