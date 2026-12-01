package ma.dentinos.dto;
import ma.dentinos.domain.entities.RendezVous;
import ma.dentinos.domain.enums.StatutRendezVous;
import java.time.LocalDate; import java.time.LocalTime;
public class RendezVousDTO {
 public Long id, patientId, medecinId; public LocalDate dateRdv; public LocalTime heureDebut,heureFin; public String motif,notes,patientNom,medecinNom; public StatutRendezVous statut;
 public RendezVousDTO(){}
 public RendezVousDTO(RendezVous r){id=r.getId();patientId=r.getPatientId();medecinId=r.getMedecinId();dateRdv=r.getDateRdv();heureDebut=r.getHeureDebut();heureFin=r.getHeureFin();motif=r.getMotif();notes=r.getNotes();statut=r.getStatut();patientNom=r.getPatientNom();medecinNom=r.getMedecinNom();}
 public RendezVous toEntity(){return new RendezVous(id,patientId,medecinId,dateRdv,heureDebut,heureFin,motif,notes,statut);}
 public Long getId(){return id;} public Long getPatientId(){return patientId;} public void setPatientId(Long v){patientId=v;} public Long getMedecinId(){return medecinId;} public void setMedecinId(Long v){medecinId=v;} public LocalDate getDateRdv(){return dateRdv;} public void setDateRdv(LocalDate v){dateRdv=v;} public LocalTime getHeureDebut(){return heureDebut;} public void setHeureDebut(LocalTime v){heureDebut=v;} public LocalTime getHeureFin(){return heureFin;} public void setHeureFin(LocalTime v){heureFin=v;} public String getMotif(){return motif;} public void setMotif(String v){motif=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public StatutRendezVous getStatut(){return statut;} public void setStatut(StatutRendezVous v){statut=v;}
}

