package pe.techsolutions.platform.report;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pe.techsolutions.platform.auth.AuthService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    private String bearer(String username) {
        return "Bearer " + authService.login(username, username + "123").token();
    }

    @Test
    void elGerenteVeElReporteCompleto() throws Exception {
        mockMvc.perform(get("/api/reports/financial").header("Authorization", bearer("gerente")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(12))
                .andExpect(jsonPath("$.categories.length()").value(4));
    }

    @Test
    void elContadorVeElReporteCompleto() throws Exception {
        mockMvc.perform(get("/api/reports/financial").header("Authorization", bearer("contador")))
                .andExpect(status().isOk());
    }

    @Test
    void elVendedorNoTieneAcceso() throws Exception {
        mockMvc.perform(get("/api/reports/financial").header("Authorization", bearer("vendedor")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void sinSesionNoHayAcceso() throws Exception {
        mockMvc.perform(get("/api/reports/financial"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenInvalidoNoTieneAcceso() throws Exception {
        mockMvc.perform(get("/api/reports/financial").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }
}