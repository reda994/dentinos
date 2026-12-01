package ma.dentinos.service.api;

import ma.dentinos.domain.entities.User;
import ma.dentinos.domain.enums.RoleType;
import java.util.List;
import java.util.Optional;

public interface AuthService {
    User login(String login, char[] password);
    void logout();
    Optional<User> getCurrentUser();
    Optional<RoleType> getCurrentRole();
    boolean isAuthorized(RoleType... allowedRoles);
    User createUser(String login, char[] password, String nom, String prenom, RoleType role);
    List<User> getUsers();
    boolean deleteUser(long id);
    boolean hasUsers();
}
