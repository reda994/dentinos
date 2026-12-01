package ma.dentinos.ui.controllers;

import ma.dentinos.domain.entities.User;
import ma.dentinos.domain.enums.RoleType;
import ma.dentinos.exceptions.AuthenticationException;
import ma.dentinos.service.api.AuthService;
import ma.dentinos.ui.view.LoginFrame;

public class LoginController {
    private final AuthService authService;
    public LoginController(AuthService authService) { this.authService = authService; }
    public User login(String login, char[] password) { return authService.login(login, password); }
    public void logout() { authService.logout(); }
    public AuthService getAuthService() { return authService; }

    /** Owns the login/session use case; the view only handles terminal input and output. */
    public void run(LoginFrame view) {
        view.line("=== DENTINOS — Authentification ===");
        if (!authService.hasUsers()) bootstrap(view);
        while (true) {
            try {
                String login = view.readLogin();
                if (login == null || login.equalsIgnoreCase("q")) return;
                char[] password = view.readPassword("Mot de passe : ");
                try {
                    User user = login(login, password);
                    view.line("Connecté : " + user.getPrenom() + " " + user.getNom() + " — rôle " + user.getRole());
                    session(view);
                } catch (AuthenticationException e) { view.line(e.getMessage()); }
                finally { java.util.Arrays.fill(password, '\0'); }
            } catch (java.util.NoSuchElementException end) { return; }
        }
    }

    private void bootstrap(LoginFrame view) {
        view.line("Aucun compte détecté. Création du compte administrateur initial.");
        while (true) {
            String login = view.readLogin();
            char[] password = view.readPassword("Nouveau mot de passe (8 caractères minimum) : ");
            char[] confirmation = view.readPassword("Confirmer le mot de passe : ");
            try {
                if (!java.util.Arrays.equals(password, confirmation)) {
                    view.line("Les mots de passe ne correspondent pas."); continue;
                }
                authService.createUser(login, password, "Administrateur", "Initial", RoleType.ADMIN);
                view.line("Compte ADMIN créé. Connectez-vous."); return;
            } catch (RuntimeException e) { view.line("Création impossible : " + e.getMessage()); }
            finally { java.util.Arrays.fill(password, '\0'); java.util.Arrays.fill(confirmation, '\0'); }
        }
    }

    private void session(LoginFrame view) {
        while (true) {
            view.line("Commandes: logout" + (authService.isAuthorized(RoleType.ADMIN) ? " | users | add-user | delete-user <id>" : ""));
            String command = view.readText("> ").trim();
            if (command.equalsIgnoreCase("logout")) { logout(); view.line("Déconnecté."); return; }
            if (command.equals("users") && authService.isAuthorized(RoleType.ADMIN)) {
                authService.getUsers().forEach(u -> view.line(u.getId() + " | " + u.getLogin() + " | " + u.getRole()));
            } else if (command.equals("add-user") && authService.isAuthorized(RoleType.ADMIN)) {
                String login = view.readLogin();
                char[] password = view.readPassword("Mot de passe (8 caractères minimum) : ");
                String nom = view.readText("Nom : ");
                String prenom = view.readText("Prénom : ");
                try {
                    RoleType role = RoleType.valueOf(view.readText("Rôle (ADMIN, MEDECIN, SECRETAIRE) : ").trim().toUpperCase());
                    authService.createUser(login, password, nom, prenom, role);
                    view.line("Utilisateur créé.");
                } catch (RuntimeException e) { view.line("Création impossible : " + e.getMessage()); }
                finally { java.util.Arrays.fill(password, '\0'); }
            } else if (command.startsWith("delete-user ") && authService.isAuthorized(RoleType.ADMIN)) {
                try { view.line(authService.deleteUser(Long.parseLong(command.substring(11).trim())) ? "Utilisateur supprimé." : "Utilisateur introuvable."); }
                catch (RuntimeException e) { view.line("Suppression impossible : " + e.getMessage()); }
            } else view.line("Commande inconnue ou accès refusé.");
        }
    }
}
