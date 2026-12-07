package pe.techsolutions.platform.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.techsolutions.platform.common.UnauthorizedException;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.UserRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private final AuthService service = new AuthService(new UserRepository(), new BCryptPasswordEncoder(4));

    @Test
    void iniciaSesionConCredencialesCorrectas() {
        LoginResult result = service.login("gerente", "gerente123");

        assertFalse(result.token().isBlank());
        assertEquals(Role.GERENTE, result.user().role());
    }

    @Test
    void aceptaElUsuarioSinImportarMayusculas() {
        assertEquals("gerente", service.login("GERENTE", "gerente123").user().username());
    }

    @Test
    void rechazaUnaContrasenaIncorrecta() {
        assertThrows(UnauthorizedException.class, () -> service.login("gerente", "incorrecta"));
    }

    @Test
    void elErrorNoRevelaSiElUsuarioExiste() {
        UnauthorizedException wrongPassword =
                assertThrows(UnauthorizedException.class, () -> service.login("gerente", "incorrecta"));
        UnauthorizedException unknownUser =
                assertThrows(UnauthorizedException.class, () -> service.login("fantasma", "gerente123"));

        assertEquals(wrongPassword.getMessage(), unknownUser.getMessage());
    }

    @Test
    void rechazaCamposVacios() {
        assertThrows(UnauthorizedException.class, () -> service.login(null, null));
    }

    @Test
    void reconoceElTokenDeUnaSesionActiva() {
        LoginResult result = service.login("contador", "contador123");

        assertEquals("contador", service.authenticate(result.token()).orElseThrow().username());
    }

    @Test
    void ignoraTokensDesconocidos() {
        assertTrue(service.authenticate("token-falso").isEmpty());
        assertTrue(service.authenticate(null).isEmpty());
    }

    @Test
    void cerrarSesionInvalidaElToken() {
        LoginResult result = service.login("gerente", "gerente123");

        service.logout(result.token());

        assertTrue(service.authenticate(result.token()).isEmpty());
    }
}