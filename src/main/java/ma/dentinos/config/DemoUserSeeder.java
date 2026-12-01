package ma.dentinos.config;

import ma.dentinos.domain.entities.Role;
import ma.dentinos.domain.entities.User;
import ma.dentinos.domain.enums.RoleType;
import ma.dentinos.repository.api.UserRepository;
import ma.dentinos.utils.PasswordUtils;

/** Seeds local demonstration accounts once, and only when the user table is empty. */
final class DemoUserSeeder {
    private DemoUserSeeder() {}

    static void seedIfEmpty(UserRepository users) {
        if (!users.findAll().isEmpty()) return;
        add(users, "admin.test", "AdminTest@2026", "Administrateur", "Test", RoleType.ADMIN);
        add(users, "medecin.test", "MedecinTest@2026", "Médecin", "Test", RoleType.MEDECIN);
        add(users, "secretaire.test", "SecretaireTest@2026", "Secrétaire", "Test", RoleType.SECRETAIRE);
    }

    private static void add(UserRepository users, String login, String password,
                            String nom, String prenom, RoleType role) {
        users.save(new User(0, login, PasswordUtils.hash(password.toCharArray()), nom, prenom,
                new Role(role), true));
    }
}
