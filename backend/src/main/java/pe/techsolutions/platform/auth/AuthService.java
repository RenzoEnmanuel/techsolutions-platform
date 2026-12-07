package pe.techsolutions.platform.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.techsolutions.platform.common.UnauthorizedException;
import pe.techsolutions.platform.user.User;
import pe.techsolutions.platform.user.UserRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    // Solo para demostración. En un sistema real las contraseñas vendrían de una base de datos.
    private static final Map<String, String> DEMO_PASSWORDS = Map.of(
            "admin", "admin123",
            "gerente", "gerente123",
            "contador", "contador123",
            "compras", "compras123",
            "vendedor", "vendedor123");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, String> passwordHashes = new HashMap<>();
    private final Map<String, User> sessions = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

        for (User user : userRepository.findAll()) {
            String password = DEMO_PASSWORDS.get(user.username());
            if (password != null) {
                passwordHashes.put(user.username(), passwordEncoder.encode(password));
            }
        }
    }

    public LoginResult login(String username, String password) {
        User user = username == null ? null : userRepository.findByUsername(username.trim()).orElse(null);
        String hash = user == null ? null : passwordHashes.get(user.username());

        if (user == null || hash == null || password == null || !passwordEncoder.matches(password, hash)) {
            throw new UnauthorizedException("Usuario o contraseña incorrectos");
        }

        String token = UUID.randomUUID().toString();
        sessions.put(token, user);
        return new LoginResult(token, user);
    }

    public Optional<User> authenticate(String token) {
        return token == null ? Optional.empty() : Optional.ofNullable(sessions.get(token));
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}