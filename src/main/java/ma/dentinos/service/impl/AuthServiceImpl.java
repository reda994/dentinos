package ma.dentinos.service.impl;

import ma.dentinos.repository.api.UserRepository;
import ma.dentinos.service.api.AuthService;
import ma.dentinos.domain.entities.Role;
import ma.dentinos.domain.entities.User;
import ma.dentinos.domain.enums.RoleType;
import ma.dentinos.exceptions.AuthenticationException;
import ma.dentinos.utils.PasswordUtils;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

/** Default authentication service implementation. */
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private User currentUser;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    @Override public synchronized User login(String login, char[] password) {
        if (login == null || login.isBlank() || password == null) throw new AuthenticationException("Identifiants invalides.");
        Optional<User> candidate = userRepository.findByLogin(login.trim());
        if (candidate.isEmpty() || !candidate.get().isActif()
                || !PasswordUtils.verify(password, candidate.get().getPasswordHash())) {
            throw new AuthenticationException("Identifiants invalides ou compte désactivé.");
        }
        currentUser = candidate.get();
        return currentUser;
    }
    @Override public synchronized void logout() { currentUser = null; }
    @Override public synchronized Optional<User> getCurrentUser() { return Optional.ofNullable(currentUser); }
    @Override public synchronized Optional<RoleType> getCurrentRole() {
        return getCurrentUser().map(u -> u.getRole().getType());
    }
    @Override public synchronized boolean isAuthorized(RoleType... allowedRoles) {
        return currentUser != null && allowedRoles != null && java.util.Arrays.stream(allowedRoles)
                .anyMatch(role -> role == currentUser.getRole().getType());
    }
    @Override public User createUser(String login, char[] password, String nom, String prenom, RoleType role) {
        Objects.requireNonNull(role, "role");
        boolean firstAccount = userRepository.findAll().isEmpty();
        if (firstAccount && role != RoleType.ADMIN) throw new AuthenticationException("Le premier compte doit être ADMIN.");
        if (!firstAccount && !isAuthorized(RoleType.ADMIN)) throw new AuthenticationException("Autorisation ADMIN requise.");
        if (login == null || login.isBlank() || password == null || password.length < 8)
            throw new IllegalArgumentException("Login obligatoire et mot de passe de 8 caractères minimum.");
        User user = new User(0, login.trim(), PasswordUtils.hash(password), nom, prenom, new Role(role), true);
        return userRepository.save(user);
    }
    @Override public List<User> getUsers() {
        if (!isAuthorized(RoleType.ADMIN)) throw new AuthenticationException("Autorisation ADMIN requise.");
        return userRepository.findAll();
    }
    @Override public boolean deleteUser(long id) {
        if (!isAuthorized(RoleType.ADMIN)) throw new AuthenticationException("Autorisation ADMIN requise.");
        if (getCurrentUser().map(User::getId).orElse(-1L) == id) throw new IllegalArgumentException("Impossible de supprimer la session active.");
        return userRepository.deleteById(id);
    }
    @Override public boolean hasUsers() { return !userRepository.findAll().isEmpty(); }
}
