package pe.techsolutions.platform.auth;

import org.springframework.stereotype.Component;
import pe.techsolutions.platform.common.ForbiddenException;
import pe.techsolutions.platform.common.UnauthorizedException;
import pe.techsolutions.platform.user.Role;
import pe.techsolutions.platform.user.User;

import java.util.Arrays;

@Component
public class AccessGuard {

    private final AuthService authService;

    public AccessGuard(AuthService authService) {
        this.authService = authService;
    }

    public User authenticated(String authorizationHeader) {
        return authService.authenticate(BearerToken.from(authorizationHeader))
                .orElseThrow(() -> new UnauthorizedException("Debes iniciar sesión"));
    }

    public User require(String authorizationHeader, Role... allowedRoles) {
        User user = authenticated(authorizationHeader);
        if (!Arrays.asList(allowedRoles).contains(user.role())) {
            throw new ForbiddenException("No tienes permiso para realizar esta acción");
        }
        return user;
    }
}