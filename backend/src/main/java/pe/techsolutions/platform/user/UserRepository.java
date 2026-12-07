package pe.techsolutions.platform.user;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private final List<User> users = List.of(
            new User(1, "admin", "Renzo Enmanuel Coaguila Palacios", Role.ADMINISTRADOR),
            new User(2, "gerente", "Jogeiber Eduardo Cardona Useche", Role.GERENTE),
            new User(3, "contador", "Daniel Eduardo Pernia Zambrano", Role.CONTADOR),
            new User(4, "compras", "Oscar Luis Osorio Dextre", Role.COMPRAS),
            new User(5, "vendedor", "Leydi Giudelia Vargas Torres", Role.VENDEDOR)
    );

    public List<User> findAll() {
        return users;
    }

    public Optional<User> findByUsername(String username) {
        return users.stream()
                .filter(user -> user.username().equalsIgnoreCase(username))
                .findFirst();
    }

    public List<User> findByRole(Role role) {
        return users.stream()
                .filter(user -> user.role() == role)
                .toList();
    }
}