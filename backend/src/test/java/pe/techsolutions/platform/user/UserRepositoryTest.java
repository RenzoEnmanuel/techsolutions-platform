package pe.techsolutions.platform.user;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryTest {

    private final UserRepository repository = new UserRepository();

    @Test
    void encuentraUsuariosPorRol() {
        List<User> gerentes = repository.findByRole(Role.GERENTE);

        assertEquals(1, gerentes.size());
        assertEquals(Role.GERENTE, gerentes.get(0).role());
    }

    @Test
    void buscaUnUsuarioPorNombreDeUsuario() {
        assertTrue(repository.findByUsername("contador").isPresent());
    }
}