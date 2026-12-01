package ma.dentinos.repository.api;
import ma.dentinos.domain.entities.RendezVous; import java.time.LocalDate; import java.util.List; import java.util.Optional;
public interface RendezVousRepository { RendezVous save(RendezVous rendezVous); RendezVous update(RendezVous rendezVous); Optional<RendezVous> findById(long id); List<RendezVous> findAll(); List<RendezVous> findByDate(LocalDate date); List<RendezVous> findPlanning(LocalDate debut, LocalDate fin); boolean hasConflict(long medecinId, LocalDate date, java.time.LocalTime debut, java.time.LocalTime fin, Long excludeId); }
