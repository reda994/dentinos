package ma.dentinos.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Database connection configuration. Startup never executes the destructive full schema script. */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private String baseUrl;
    private String dbName;
    private String user;
    private String password;

    private DatabaseConnection() { loadProperties(); initializeDatabase(); }
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }
    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) throw new IllegalStateException("application.properties introuvable.");
            Properties prop = new Properties(); prop.load(input);
            baseUrl = prop.getProperty("db.url"); dbName = prop.getProperty("db.dbname", "dentinos_db");
            user = prop.getProperty("db.user"); password = prop.getProperty("db.password", "");
            Class.forName(prop.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
            if (baseUrl == null || user == null || !dbName.matches("[A-Za-z0-9_]+"))
                throw new IllegalStateException("Configuration DB incomplète.");
        } catch (Exception ex) { throw new IllegalStateException("Configuration MySQL invalide: " + ex.getMessage(), ex); }
    }
    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(baseUrl, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName + "`");
        } catch (SQLException e) { throw new IllegalStateException("Connexion à MySQL impossible: " + e.getMessage(), e); }
    }
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(baseUrl + dbName + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", user, password);
    }
}
