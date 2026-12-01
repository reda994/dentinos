package ma.dentinos.repository.jdbcMySql;

import ma.dentinos.config.DatabaseConnection;
import ma.dentinos.domain.entities.Role;
import ma.dentinos.domain.entities.User;
import ma.dentinos.domain.enums.RoleType;
import ma.dentinos.exceptions.DataAccessException;
import ma.dentinos.repository.api.UserRepository;
import java.sql.*;
import java.util.*;

/** MySQL persistence. Role is stored as an enum value on user; no role table is used. */
public class UserRepositoryJdbc implements UserRepository {
    private final DatabaseConnection database;
    public UserRepositoryJdbc() { this(DatabaseConnection.getInstance()); }
    public UserRepositoryJdbc(DatabaseConnection database) { this.database = Objects.requireNonNull(database); ensureSchema(); }

    private void ensureSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS `user` (id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "login VARCHAR(60) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL, "
                + "nom VARCHAR(100) NOT NULL, prenom VARCHAR(100) NOT NULL, "
                + "role ENUM('ADMIN','MEDECIN','SECRETAIRE') NOT NULL, actif BOOLEAN NOT NULL DEFAULT TRUE, "
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB";
        try (Connection c = database.getConnection(); Statement s = c.createStatement()) { s.execute(sql); }
        catch (SQLException e) { throw new DataAccessException("Création de la table user impossible", e); }
    }

    public Optional<User> findByLogin(String login) {
        String sql = "SELECT id, login, password_hash, nom, prenom, role, actif FROM `user` WHERE login = ?";
        try (Connection c = database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, login);
            try (ResultSet r = s.executeQuery()) { return r.next() ? Optional.of(map(r)) : Optional.empty(); }
        } catch (SQLException e) { throw new DataAccessException("Lecture utilisateur impossible", e); }
    }
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (Connection c = database.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT id, login, password_hash, nom, prenom, role, actif FROM `user` ORDER BY id")) {
            while (r.next()) users.add(map(r));
            return users;
        } catch (SQLException e) { throw new DataAccessException("Lecture des utilisateurs impossible", e); }
    }
    public User save(User user) {
        Objects.requireNonNull(user); Objects.requireNonNull(user.getRole());
        try (Connection c = database.getConnection()) {
            if (user.getId() <= 0) {
                String sql = "INSERT INTO `user` (login,password_hash,nom,prenom,role,actif) VALUES (?,?,?,?,?,?)";
                try (PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    bind(s,user); s.executeUpdate();
                    try (ResultSet keys = s.getGeneratedKeys()) { if (keys.next()) user.setId(keys.getLong(1)); }
                }
            } else {
                String sql = "UPDATE `user` SET login=?,password_hash=?,nom=?,prenom=?,role=?,actif=? WHERE id=?";
                try (PreparedStatement s = c.prepareStatement(sql)) { bind(s,user); s.setLong(7,user.getId()); s.executeUpdate(); }
            }
            return user;
        } catch (SQLException e) { throw new DataAccessException("Enregistrement utilisateur impossible", e); }
    }
    public boolean deleteById(long id) {
        try (Connection c = database.getConnection(); PreparedStatement s = c.prepareStatement("DELETE FROM `user` WHERE id=?")) {
            s.setLong(1,id); return s.executeUpdate() > 0;
        } catch (SQLException e) { throw new DataAccessException("Suppression utilisateur impossible", e); }
    }
    private void bind(PreparedStatement s, User u) throws SQLException {
        s.setString(1,u.getLogin()); s.setString(2,u.getPasswordHash()); s.setString(3,u.getNom());
        s.setString(4,u.getPrenom()); s.setString(5,u.getRole().getType().name()); s.setBoolean(6,u.isActif());
    }
    private User map(ResultSet r) throws SQLException {
        return new User(r.getLong("id"),r.getString("login"),r.getString("password_hash"),
                r.getString("nom"),r.getString("prenom"),new Role(RoleType.valueOf(r.getString("role"))),r.getBoolean("actif"));
    }
}
