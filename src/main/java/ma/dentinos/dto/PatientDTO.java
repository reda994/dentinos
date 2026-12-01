package ma.dentinos.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Données d'un patient destinées aux échanges entre les couches de l'application.
 * Les champs correspondent à la table SQL {@code patients}.
 *
 * <p>La conversion vers/depuis {@code Patient} sera ajoutée quand cette entité
 * exposera ses champs et accesseurs. Le fichier Patient.java du dépôt ne définit
 * actuellement que son package.</p>
 */
public class PatientDTO {

    private long idPatient;
    private Long idUtilisateur;
    private String nom;
    private String prenom;
    private Integer age;
    private LocalDate dateNaissance;
    private String sexe;
    private String cin;
    private String telephone;
    private String email;
    private String adresse;
    private String profession;
    private String groupeSanguin;
    private String mutuelle;
    private String numeroAssurance;
    private String contactUrgenceNom;
    private String contactUrgenceTelephone;
    private boolean archive;
    private LocalDateTime dateArchivage;

    public PatientDTO() {
    }

    public PatientDTO(long idPatient, String nom, String prenom, String telephone, String cin) {
        this.idPatient = idPatient;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.cin = cin;
    }

    public long getIdPatient() { return idPatient; }
    public void setIdPatient(long idPatient) { this.idPatient = idPatient; }

    public Long getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Long idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }

    public String getMutuelle() { return mutuelle; }
    public void setMutuelle(String mutuelle) { this.mutuelle = mutuelle; }

    public String getNumeroAssurance() { return numeroAssurance; }
    public void setNumeroAssurance(String numeroAssurance) { this.numeroAssurance = numeroAssurance; }

    public String getContactUrgenceNom() { return contactUrgenceNom; }
    public void setContactUrgenceNom(String contactUrgenceNom) {
        this.contactUrgenceNom = contactUrgenceNom;
    }

    public String getContactUrgenceTelephone() { return contactUrgenceTelephone; }
    public void setContactUrgenceTelephone(String contactUrgenceTelephone) {
        this.contactUrgenceTelephone = contactUrgenceTelephone;
    }

    public boolean isArchive() { return archive; }
    public void setArchive(boolean archive) { this.archive = archive; }

    public LocalDateTime getDateArchivage() { return dateArchivage; }
    public void setDateArchivage(LocalDateTime dateArchivage) {
        this.dateArchivage = dateArchivage;
    }
}
