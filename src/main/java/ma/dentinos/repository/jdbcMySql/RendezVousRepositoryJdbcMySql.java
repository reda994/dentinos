package ma.dentinos.repository.jdbcMySql;

import ma.dentinos.config.DatabaseConnection;
import ma.dentinos.domain.entities.RendezVous;
import ma.dentinos.domain.enums.StatutRendezVous;
import ma.dentinos.repository.api.RendezVousRepository;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RendezVousRepositoryJdbcMySql implements RendezVousRepository {
    private static final String SELECT = "SELECT r.id_rdv, r.id_patient, r.id_medecin, r.date_rdv, r.heure_debut, r.heure_fin, r.motif, r.notes, r.statut, "
            + "CONCAT(p.prenom, ' ', p.nom) AS patient_nom, CONCAT(u.prenom, ' ', u.nom) AS medecin_nom "
            + "FROM rendez_vous r JOIN patients p ON p.id_patient = r.id_patient "
            + "JOIN medecins m ON m.id_utilisateur = r.id_medecin "
            + "JOIN utilisateurs u ON u.id_utilisateur = m.id_utilisateur ";

    private Connection connection() {
        try { return DatabaseConnection.getInstance().getConnection(); }
        catch (SQLException e) { throw new IllegalStateException("Connexion à la base impossible", e); }
    }
    private RendezVous map(ResultSet rs) throws SQLException {
        RendezVous rdv = new RendezVous(rs.getLong("id_rdv"), rs.getLong("id_patient"), rs.getLong("id_medecin"),
                rs.getDate("date_rdv").toLocalDate(), rs.getTime("heure_debut").toLocalTime(), rs.getTime("heure_fin").toLocalTime(),
                rs.getString("motif"), rs.getString("notes"), StatutRendezVous.valueOf(rs.getString("statut")));
        rdv.setPatientNom(rs.getString("patient_nom"));
        rdv.setMedecinNom(rs.getString("medecin_nom"));
        return rdv;
    }
    private void bind(PreparedStatement ps, RendezVous rdv) throws SQLException {
        ps.setLong(1, rdv.getPatientId()); ps.setLong(2, rdv.getMedecinId());
        ps.setDate(3, Date.valueOf(rdv.getDateRdv())); ps.setTime(4, Time.valueOf(rdv.getHeureDebut()));
        ps.setTime(5, Time.valueOf(rdv.getHeureFin())); ps.setString(6, rdv.getMotif());
        ps.setString(7, rdv.getNotes()); ps.setString(8, rdv.getStatut().name());
    }
    @Override public RendezVous save(RendezVous rdv) {
        String sql = "INSERT INTO rendez_vous (id_patient,id_medecin,date_rdv,heure_debut,heure_fin,motif,notes,statut) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, rdv); ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) rdv.setId(keys.getLong(1)); }
            return rdv;
        } catch (SQLException e) { throw new IllegalStateException("Création du rendez-vous impossible", e); }
    }
    @Override public RendezVous update(RendezVous rdv) {
        String sql = "UPDATE rendez_vous SET id_patient=?,id_medecin=?,date_rdv=?,heure_debut=?,heure_fin=?,motif=?,notes=?,statut=? WHERE id_rdv=?";
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, rdv); ps.setLong(9, rdv.getId());
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("Rendez-vous introuvable : " + rdv.getId());
            return rdv;
        } catch (SQLException e) { throw new IllegalStateException("Modification du rendez-vous impossible", e); }
    }
    @Override public Optional<RendezVous> findById(long id) { return query(SELECT + "WHERE r.id_rdv=?", ps -> ps.setLong(1, id)).stream().findFirst(); }
    @Override public List<RendezVous> findAll() { return query(SELECT + "ORDER BY r.date_rdv,r.heure_debut", ps -> {}); }
    @Override public List<RendezVous> findByDate(LocalDate date) {
        return query(SELECT + "WHERE r.date_rdv=? ORDER BY r.heure_debut", ps -> ps.setDate(1, Date.valueOf(date)));
    }
    @Override public List<RendezVous> findPlanning(LocalDate debut, LocalDate fin) {
        return query(SELECT + "WHERE r.date_rdv BETWEEN ? AND ? ORDER BY r.date_rdv,r.heure_debut", ps -> {
            ps.setDate(1, Date.valueOf(debut)); ps.setDate(2, Date.valueOf(fin));
        });
    }
    @Override public boolean hasConflict(long medecinId, LocalDate date, LocalTime debut, LocalTime fin, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM rendez_vous WHERE id_medecin=? AND date_rdv=? "
                + "AND statut IN ('EN_ATTENTE','CONFIRME') AND heure_debut<? AND heure_fin>?"
                + (excludeId == null ? "" : " AND id_rdv<>?");
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, medecinId); ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(fin)); ps.setTime(4, Time.valueOf(debut));
            if (excludeId != null) ps.setLong(5, excludeId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1) > 0; }
        } catch (SQLException e) { throw new IllegalStateException("Vérification des conflits impossible", e); }
    }
    private List<RendezVous> query(String sql, Binder binder) {
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<RendezVous> result = new ArrayList<>(); while (rs.next()) result.add(map(rs)); return result;
            }
        } catch (SQLException e) { throw new IllegalStateException("Lecture des rendez-vous impossible", e); }
    }
    @FunctionalInterface private interface Binder { void bind(PreparedStatement ps) throws SQLException; }
}



