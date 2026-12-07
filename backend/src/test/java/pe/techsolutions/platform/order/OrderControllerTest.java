package pe.techsolutions.platform.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pe.techsolutions.platform.auth.AuthService;
import pe.techsolutions.platform.user.User;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private OrderService orderService;

    private String bearer(String username) {
        return "Bearer " + authService.login(username, username + "123").token();
    }

    private OrderView newOrder() {
        User seller = authService.login("vendedor", "vendedor123").user();
        return orderService.create(List.of(new OrderLineRequest(4L, 1)), seller);
    }

    @Test
    void exigeSesionParaVerLosPedidos() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elVendedorCreaUnPedido() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .header("Authorization", bearer("vendedor"))
                        .contentType("application/json")
                        .content("{\"items\":[{\"productId\":4,\"quantity\":1}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.history.length()").value(1))
                .andExpect(jsonPath("$.canUndo").value(false));
    }

    @Test
    void elContadorNoPuedeCrearPedidos() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .header("Authorization", bearer("contador"))
                        .contentType("application/json")
                        .content("{\"items\":[{\"productId\":4,\"quantity\":1}]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void elContadorPuedeVerLosPedidos() throws Exception {
        mockMvc.perform(get("/api/orders").header("Authorization", bearer("contador")))
                .andExpect(status().isOk());
    }

    @Test
    void aplicaUnDescuentoYSePuedeDeshacer() throws Exception {
        OrderView order = newOrder();

        mockMvc.perform(post("/api/orders/" + order.id() + "/discount")
                        .header("Authorization", bearer("vendedor"))
                        .contentType("application/json")
                        .content("{\"percent\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountPercent").value(10))
                .andExpect(jsonPath("$.canUndo").value(true));

        mockMvc.perform(post("/api/orders/" + order.id() + "/undo")
                        .header("Authorization", bearer("vendedor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountPercent").value(0))
                .andExpect(jsonPath("$.canUndo").value(false));
    }

    @Test
    void procesaConYapeYSePuedeDeshacer() throws Exception {
        OrderView order = newOrder();

        mockMvc.perform(post("/api/orders/" + order.id() + "/process")
                        .header("Authorization", bearer("vendedor"))
                        .contentType("application/json")
                        .content("{\"gateway\":\"YAPE\",\"payer\":\"987654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSED"))
                .andExpect(jsonPath("$.paymentGateway").value("YAPE"));

        mockMvc.perform(post("/api/orders/" + order.id() + "/undo")
                        .header("Authorization", bearer("vendedor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void unPagoRechazadoDejaElPedidoSinCambios() throws Exception {
        OrderView order = newOrder();

        mockMvc.perform(post("/api/orders/" + order.id() + "/process")
                        .header("Authorization", bearer("vendedor"))
                        .contentType("application/json")
                        .content("{\"gateway\":\"YAPE\",\"payer\":\"123\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void noSePuedeDeshacerUnPedidoSinAcciones() throws Exception {
        OrderView order = newOrder();

        mockMvc.perform(post("/api/orders/" + order.id() + "/undo")
                        .header("Authorization", bearer("vendedor")))
                .andExpect(status().isConflict());
    }

    @Test
    void respondeNoEncontradoParaUnPedidoInexistente() throws Exception {
        mockMvc.perform(post("/api/orders/9999/cancel")
                        .header("Authorization", bearer("vendedor")))
                .andExpect(status().isNotFound());
    }
}