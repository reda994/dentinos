package ma.dentinos.service.impl;

import ma.dentinos.domain.enums.StatutRendezVous;
import ma.dentinos.dto.RendezVousDTO;
import ma.dentinos.repository.api.RendezVousRepository;
import ma.dentinos.service.api.RendezVousService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class RendezVousServiceImpl implements RendezVousService {
    private final RendezVousRepository repository;
    public RendezVousServiceImpl(RendezVousRepository repository) { this.repository = Objects.requireNonNull(repository); }

    public RendezVousDTO creer(RendezVousDTO dto) {
        valider(dto);
        if (dto.statut == null) dto.statut = StatutRendezVous.EN_ATTENTE;
        verifierConflit(dto, null);
        return new RendezVousDTO(repository.save(dto.toEntity()));
    }
    public RendezVousDTO modifier(RendezVousDTO dto) {
        if (dto == null || dto.id == null) throw new IllegalArgumentException("Identifiant du rendez-vous requis.");
        valider(dto);
        if (repository.findById(dto.id).isEmpty()) throw new IllegalArgumentException("Rendez-vous introuvable.");
        verifierConflit(dto, dto.id);
        if (dto.statut == null) dto.statut = StatutRendezVous.EN_ATTENTE;
        return new RendezVousDTO(repository.update(dto.toEntity()));
    }
    private void valider(RendezVousDTO dto) {
        if (dto == null || dto.patientId == null || dto.medecinId == null || dto.dateRdv == null
                || dto.heureDebut == null || dto.heureFin == null || !dto.heureFin.isAfter(dto.heureDebut))
            throw new IllegalArgumentException("Patient, médecin, date et horaires valides requis.");
    }
    private void verifierConflit(RendezVousDTO dto, Long exclusion) {
        if (dto.statut != StatutRendezVous.ANNULE && dto.statut != StatutRendezVous.TERMINE
                && repository.hasConflict(dto.medecinId, dto.dateRdv, dto.heureDebut, dto.heureFin, exclusion))
            throw new IllegalStateException("Le médecin a déjà un rendez-vous sur ce créneau.");
    }
    public void annuler(long id) { changerStatut(id, StatutRendezVous.ANNULE.name()); }
    public RendezVousDTO changerStatut(long id, String statut) {
        if (statut == null) throw new IllegalArgumentException("Statut requis.");
        final StatutRendezVous nouveau;
        try { nouveau = StatutRendezVous.valueOf(statut.trim().toUpperCase()); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Statut de rendez-vous invalide : " + statut, ex); }
        RendezVousDTO dto = repository.findById(id).map(RendezVousDTO::new)
                .orElseThrow(() -> new IllegalArgumentException("Rendez-vous introuvable."));
        dto.statut = nouveau;
        return new RendezVousDTO(repository.update(dto.toEntity()));
    }
    public List<RendezVousDTO> lister() { return repository.findAll().stream().map(RendezVousDTO::new).toList(); }
    public List<RendezVousDTO> planning(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || fin.isBefore(debut)) throw new IllegalArgumentException("Période de planning invalide.");
        return repository.findPlanning(debut, fin).stream().map(RendezVousDTO::new).toList();
    }
}





