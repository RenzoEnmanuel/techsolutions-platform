package pe.techsolutions.platform.inventory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pe.techsolutions.platform.auth.AuthService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryControllerTest {

    // Producto 12 (Hub USB-C 7 en 1): stock 25, mínimo 8.
    private static final long PRODUCT_ID = 12L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private AuthService authService;

    @AfterEach
    void restaurarProducto() {
        inventoryService.updateStock(PRODUCT_ID, 25);
        inventoryService.updateMinStock(PRODUCT_ID, 8);
    }

    private String bearer(String username) {
        return "Bearer " + authService.login(username, username + "123").token();
    }

    @Test
    void devuelveElInventarioCompleto() throws Exception {
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)));
    }

    @Test
    void actualizaElStockDeUnProducto() throws Exception {
        mockMvc.perform(put("/api/inventory/12/stock")
                        .contentType("application/json")
                        .content("{\"stock\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(20))
                .andExpect(jsonPath("$.lowStock").value(false));
    }

    @Test
    void avisaAlGerenteCuandoElStockCaeBajoElMinimo() throws Exception {
        mockMvc.perform(put("/api/inventory/12/stock")
                        .contentType("application/json")
                        .content("{\"stock\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lowStock").value(true));

        mockMvc.perform(get("/api/notifications").header("Authorization", bearer("gerente")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].message", hasItem(containsString("Hub USB-C 7 en 1"))));
    }

    @Test
    void noAvisaAlVendedor() throws Exception {
        mockMvc.perform(put("/api/inventory/12/stock")
                        .contentType("application/json")
                        .content("{\"stock\":2}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/notifications").header("Authorization", bearer("vendedor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void permiteConfigurarElMinimoPorProducto() throws Exception {
        mockMvc.perform(put("/api/inventory/12/min-stock")
                        .contentType("application/json")
                        .content("{\"minStock\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minStock").value(30))
                .andExpect(jsonPath("$.lowStock").value(true));
    }

    @Test
    void rechazaStockNegativo() throws Exception {
        mockMvc.perform(put("/api/inventory/12/stock")
                        .contentType("application/json")
                        .content("{\"stock\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void respondeNoEncontradoSiElProductoNoExiste() throws Exception {
        mockMvc.perform(put("/api/inventory/999/stock")
                        .contentType("application/json")
                        .content("{\"stock\":5}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void exigeSesionParaVerLasNotificaciones() throws Exception {
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isUnauthorized());
    }
}