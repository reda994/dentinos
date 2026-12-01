package ma.dentinos.service.api;
import ma.dentinos.dto.RendezVousDTO; import java.time.LocalDate; import java.util.List;
public interface RendezVousService { RendezVousDTO creer(RendezVousDTO dto); RendezVousDTO modifier(RendezVousDTO dto); void annuler(long id); RendezVousDTO changerStatut(long id,String statut); List<RendezVousDTO> lister(); List<RendezVousDTO> planning(LocalDate debut,LocalDate fin); }
