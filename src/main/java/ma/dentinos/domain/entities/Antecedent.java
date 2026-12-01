package ma.dentinos.domain.entities;

import java.time.LocalDateTime;

/** Représente un antécédent médical et, s'il est lié à un patient, ses détails de liaison. */
public class Antecedent {

    private long idAntecedent;
    private String code;
    private String type;
    private String libelle;
    private String description;
    private String priorite;
    private boolean actif;

    // Ces deux champs proviennent de la table de liaison patient_antecedents.
    private LocalDateTime dateAjout;
    private String commentaire;

    public Antecedent() {
    }

    public Antecedent(long idAntecedent, String code, String type, String libelle,
                      String description, String priorite, boolean actif) {
        this.idAntecedent = idAntecedent;
        this.code = code;
        this.type = type;
        this.libelle = libelle;
        this.description = description;
        this.priorite = priorite;
        this.actif = actif;
    }

    public long getIdAntecedent() { return idAntecedent; }
    public void setIdAntecedent(long idAntecedent) { this.idAntecedent = idAntecedent; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriorite() { return priorite; }
    public void setPriorite(String priorite) { this.priorite = priorite; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public LocalDateTime getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDateTime dateAjout) { this.dateAjout = dateAjout; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
