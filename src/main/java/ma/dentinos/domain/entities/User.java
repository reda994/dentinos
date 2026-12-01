package ma.dentinos.domain.entities;

import java.util.Objects;

public class User {
    private long id;
    private String login;
    private String passwordHash;
    private String nom;
    private String prenom;
    private Role role;
    private boolean actif = true;

    public User() {}
    public User(long id, String login, String passwordHash, String nom, String prenom, Role role, boolean actif) {
        this.id = id; this.login = login; this.passwordHash = passwordHash; this.nom = nom;
        this.prenom = prenom; this.role = role; this.actif = actif;
    }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    @Override public boolean equals(Object o) { return o instanceof User u && id == u.id; }
    @Override public int hashCode() { return Objects.hash(id); }
}
