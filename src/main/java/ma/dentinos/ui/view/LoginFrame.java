package ma.dentinos.ui.view;

import ma.dentinos.ui.controllers.LoginController;
import java.io.Console;
import java.util.Scanner;

/** Terminal authentication view. Kept separate from the application entry point and use cases. */
public class LoginFrame {
    private final LoginController controller;
    private final Console console = System.console();
    private final Scanner scanner = new Scanner(System.in);

    public LoginFrame(LoginController controller) { this.controller = controller; }
    public void show() { controller.run(this); }
    public String readLogin() { return readText("Identifiant : "); }
    public char[] readPassword(String prompt) {
        out(prompt);
        String value = console != null ? new String(console.readPassword()) : scanner.nextLine();
        return value.toCharArray();
    }
    public String readText(String prompt) {
        out(prompt);
        return console != null ? console.readLine() : scanner.nextLine();
    }
    public void out(String message) { if (console != null) console.printf("%s", message); else System.out.print(message); }
    public void line(String message) { if (console != null) console.printf("%s%n", message); else System.out.println(message); }
}
