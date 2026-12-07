package pe.techsolutions.platform.user;

public record User(long id, String username, String fullName, Role role) {
}