package pe.techsolutions.platform.auth;

import pe.techsolutions.platform.user.User;

public record LoginResult(String token, User user) {
}