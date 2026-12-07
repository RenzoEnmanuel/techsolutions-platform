package pe.techsolutions.platform.report;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.techsolutions.platform.auth.AuthService;
import pe.techsolutions.platform.common.ForbiddenException;
import pe.techsolutions.platform.common.UnauthorizedException;
import pe.techsolutions.platform.user.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportServiceProxyTest {

    private static class StubReportService implements ReportService {
        private final FinancialReport report = new FinancialReport(
                Instant.EPOCH, "Precio estándar", 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, 0, List.of());
        int calls = 0;

        @Override
        public FinancialReport getFinancialReport(String accessToken) {
            calls++;
            return report;
        }
    }

    private final AuthService authService = new AuthService(new UserRepository(), new BCryptPasswordEncoder(4));
    private final StubReportService real = new StubReportService();
    private final ReportServiceProxy proxy = new ReportServiceProxy(real, authService);

    private String tokenOf(String username) {
        return authService.login(username, username + "123").token();
    }

    @Test
    void permiteElAccesoAlGerente() {
        assertNotNull(proxy.getFinancialReport(tokenOf("gerente")));
        assertEquals(1, real.calls);
    }

    @Test
    void permiteElAccesoAlContador() {
        assertNotNull(proxy.getFinancialReport(tokenOf("contador")));
        assertEquals(1, real.calls);
    }

    @Test
    void deniegaElAccesoAlRestoDeLosRoles() {
        for (String username : List.of("admin", "compras", "vendedor")) {
            String token = tokenOf(username);
            assertThrows(ForbiddenException.class, () -> proxy.getFinancialReport(token));
        }
        assertEquals(0, real.calls);
    }

    @Test
    void exigeCredenciales() {
        assertThrows(UnauthorizedException.class, () -> proxy.getFinancialReport(null));
        assertEquals(0, real.calls);
    }

    @Test
    void rechazaUnTokenInvalido() {
        assertThrows(UnauthorizedException.class, () -> proxy.getFinancialReport("token-falso"));
        assertEquals(0, real.calls);
    }

    @Test
    void rechazaUnaSesionCerrada() {
        String token = tokenOf("gerente");
        authService.logout(token);

        assertThrows(UnauthorizedException.class, () -> proxy.getFinancialReport(token));
        assertEquals(0, real.calls);
    }
}