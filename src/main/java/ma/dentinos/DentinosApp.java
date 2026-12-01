package ma.dentinos;

import ma.dentinos.config.ApplicationContext;
import ma.dentinos.ui.controllers.LoginController;
import ma.dentinos.ui.view.LoginFrame;

/** Application composition root: wires the authentication flow and starts it. */
public final class DentinosApp {
    private DentinosApp() {}

    public static void main(String[] args) {
        try {
            LoginController loginController = new LoginController(ApplicationContext.getInstance().getAuthService());
            new LoginFrame(loginController).show();
        } catch (RuntimeException e) {
            System.err.println("Démarrage impossible : " + e.getMessage());
        }
    }
}
