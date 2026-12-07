package pe.techsolutions.platform.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.techsolutions.platform.auth.AuthService;
import pe.techsolutions.platform.common.ForbiddenException;
import pe.techsolutions.platform.common.UnauthorizedException;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public class ReportServiceProxy implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceProxy.class);
    private static final Set<Role> ALLOWED_ROLES = EnumSet.of(Role.GERENTE, Role.CONTADOR);

    private final ReportService realService;
    private final AuthService authService;

    public ReportServiceProxy(ReportService realService, AuthService authService) {
        this.realService = realService;
        this.authService = authService;
    }

    @Override
    public FinancialReport getFinancialReport(String accessToken) {
        Optional<User> authenticated = authService.authenticate(accessToken);

        if (authenticated.isEmpty()) {
            log.warn("Acceso a reportes DENEGADO: credenciales ausentes o inválidas");
            throw new UnauthorizedException("Debes iniciar sesión para ver los reportes financieros");
        }

        User user = authenticated.get();
        if (!ALLOWED_ROLES.contains(user.role())) {
            log.warn("Acceso a reportes DENEGADO: {} ({})", user.username(), user.role());
            throw new ForbiddenException(
                    "Los reportes financieros solo están disponibles para el Gerente y el Contador");
        }

        log.info("Acceso a reportes PERMITIDO: {} ({})", user.username(), user.role());
        return realService.getFinancialReport(accessToken);
    }
}