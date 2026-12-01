package ma.dentinos.domain.entities;

import ma.dentinos.domain.enums.StatutRendezVous;
import java.time.LocalDate;
import java.time.LocalTime;

public class RendezVous {
    private Long id, patientId, medecinId;
    private LocalDate dateRdv;
    private LocalTime heureDebut, heureFin;
    private String motif, notes, patientNom, medecinNom;
    private StatutRendezVous statut;
    public RendezVous() {}
    public RendezVous(Long id, Long patientId, Long medecinId, LocalDate dateRdv, LocalTime heureDebut, LocalTime heureFin, String motif, String notes, StatutRendezVous statut) {
        this.id=id; this.patientId=patientId; this.medecinId=medecinId; this.dateRdv=dateRdv; this.heureDebut=heureDebut; this.heureFin=heureFin; this.motif=motif; this.notes=notes; this.statut=statut;
    }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getPatientId(){return patientId;} public void setPatientId(Long v){patientId=v;}
    public Long getMedecinId(){return medecinId;} public void setMedecinId(Long v){medecinId=v;}
    public LocalDate getDateRdv(){return dateRdv;} public void setDateRdv(LocalDate v){dateRdv=v;}
    public LocalTime getHeureDebut(){return heureDebut;} public void setHeureDebut(LocalTime v){heureDebut=v;}
    public LocalTime getHeureFin(){return heureFin;} public void setHeureFin(LocalTime v){heureFin=v;}
    public String getMotif(){return motif;} public void setMotif(String v){motif=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    public String getPatientNom(){return patientNom;} public void setPatientNom(String v){patientNom=v;}
    public String getMedecinNom(){return medecinNom;} public void setMedecinNom(String v){medecinNom=v;}
    public StatutRendezVous getStatut(){return statut;} public void setStatut(StatutRendezVous v){statut=v;}
}
