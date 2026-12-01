package ma.dentinos.domain.entities;

import java.time.LocalDateTime;

/** Représente le dossier médical associé à un patient. */
public class DossierMedical {

    private long idDossier;
    private String numeroDossier;
    private long idPatient;
    private Long idMedecinCreateur;
    private String notesGenerales;
    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereMiseAJour;

    public DossierMedical() {
    }

    public DossierMedical(long idDossier, String numeroDossier, long idPatient,
                          Long idMedecinCreateur, String notesGenerales,
                          LocalDateTime dateCreation, LocalDateTime dateDerniereMiseAJour) {
        this.idDossier = idDossier;
        this.numeroDossier = numeroDossier;
        this.idPatient = idPatient;
        this.idMedecinCreateur = idMedecinCreateur;
        this.notesGenerales = notesGenerales;
        this.dateCreation = dateCreation;
        this.dateDerniereMiseAJour = dateDerniereMiseAJour;
    }

    public long getIdDossier() { return idDossier; }
    public void setIdDossier(long idDossier) { this.idDossier = idDossier; }

    public String getNumeroDossier() { return numeroDossier; }
    public void setNumeroDossier(String numeroDossier) { this.numeroDossier = numeroDossier; }

    public long getIdPatient() { return idPatient; }
    public void setIdPatient(long idPatient) { this.idPatient = idPatient; }

    public Long getIdMedecinCreateur() { return idMedecinCreateur; }
    public void setIdMedecinCreateur(Long idMedecinCreateur) { this.idMedecinCreateur = idMedecinCreateur; }

    public String getNotesGenerales() { return notesGenerales; }
    public void setNotesGenerales(String notesGenerales) { this.notesGenerales = notesGenerales; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateDerniereMiseAJour() { return dateDerniereMiseAJour; }
    public void setDateDerniereMiseAJour(LocalDateTime dateDerniereMiseAJour) {
        this.dateDerniereMiseAJour = dateDerniereMiseAJour;
    }
}
