package ma.dentinos.repository.jdbcMySql;

import ma.dentinos.config.DatabaseConnection;
import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;
import ma.dentinos.repository.api.PatientRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implémentation JDBC/MySQL du repository des patients. */
public class PatientRepositoryJdbcMySql implements PatientRepository {

    private static final String SELECT_PATIENT_COLUMNS = """
            SELECT id_patient, id_utilisateur, nom, prenom, age, date_naissance, sexe,
                   cin, telephone, email, adresse, profession, groupe_sanguin, mutuelle,
                   numero_assurance, contact_urgence_nom, contact_urgence_telephone,
                   archive, date_archivage
            FROM patients
            """;

    private final DatabaseConnection databaseConnection;

    public PatientRepositoryJdbcMySql() {
        this(DatabaseConnection.getInstance());
    }

    /** Constructeur permettant d'injecter le fournisseur de connexions. */
    public PatientRepositoryJdbcMySql(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public List<PatientDTO> rechercher(String critere) throws SQLException {
        String terme = critere == null ? "" : critere.trim().toLowerCase();
        String sql = SELECT_PATIENT_COLUMNS + """
                WHERE archive = FALSE
                  AND (LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ?
                       OR LOWER(telephone) LIKE ? OR LOWER(cin) LIKE ?)
                ORDER BY nom, prenom
                """;
        List<PatientDTO> patients = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String motif = "%" + terme + "%";
            for (int index = 1; index <= 4; index++) {
                statement.setString(index, motif);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    patients.add(mapPatient(resultSet));
                }
            }
        }
        return patients;
    }

    @Override
    public List<PatientDTO> listerActifs() throws SQLException {
        String sql = SELECT_PATIENT_COLUMNS + " WHERE archive = FALSE ORDER BY nom, prenom";
        List<PatientDTO> patients = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                patients.add(mapPatient(resultSet));
            }
        }
        return patients;
    }

    @Override
    public Optional<PatientDTO> trouverParId(long idPatient) throws SQLException {
        String sql = SELECT_PATIENT_COLUMNS + " WHERE id_patient = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapPatient(resultSet)) : Optional.empty();
            }
        }
    }

    @Override
    public long ajouter(PatientDTO patient) throws SQLException {
        String sql = """
                INSERT INTO patients (
                    id_utilisateur, nom, prenom, age, date_naissance, sexe, cin, telephone,
                    email, adresse, profession, groupe_sanguin, mutuelle, numero_assurance,
                    contact_urgence_nom, contact_urgence_telephone
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            binderPatient(statement, patient, 1);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("L'insertion du patient n'a retourné aucun identifiant.");
            }
        }
    }

    @Override
    public boolean modifier(PatientDTO patient) throws SQLException {
        String sql = """
                UPDATE patients SET
                    id_utilisateur = ?, nom = ?, prenom = ?, age = ?, date_naissance = ?,
                    sexe = ?, cin = ?, telephone = ?, email = ?, adresse = ?, profession = ?,
                    groupe_sanguin = ?, mutuelle = ?, numero_assurance = ?,
                    contact_urgence_nom = ?, contact_urgence_telephone = ?
                WHERE id_patient = ? AND archive = FALSE
                """;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binderPatient(statement, patient, 1);
            statement.setLong(17, patient.getIdPatient());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existe(long idPatient) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE id_patient = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    @Override
    public boolean cinExiste(String cin, long idPatientExclu) throws SQLException {
        return valeurExiste("cin", cin, idPatientExclu);
    }

    @Override
    public boolean emailExiste(String email, long idPatientExclu) throws SQLException {
        return valeurExiste("email", email, idPatientExclu);
    }

    private boolean valeurExiste(String colonne, String valeur, long idPatientExclu) throws SQLException {
        if (valeur == null || valeur.isBlank()) {
            return false;
        }
        String sql = """
                SELECT 1 FROM patients
                WHERE id_patient <> ?
                  AND ((? = 'cin' AND LOWER(cin) = LOWER(?))
                    OR (? = 'email' AND LOWER(email) = LOWER(?)))
                LIMIT 1
                """;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatientExclu);
            statement.setString(2, colonne);
            statement.setString(3, valeur.trim());
            statement.setString(4, colonne);
            statement.setString(5, valeur.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    @Override
    public boolean archiver(long idPatient) throws SQLException {
        String sql = "UPDATE patients SET archive = TRUE, date_archivage = CURRENT_TIMESTAMP "
                + "WHERE id_patient = ? AND archive = FALSE";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<DossierMedical> trouverDossierMedical(long idPatient) throws SQLException {
        String sql = """
                SELECT id_dossier, numero_dossier, id_patient, id_medecin_createur,
                       notes_generales, date_creation, date_derniere_mise_a_jour
                FROM dossiers_medicaux WHERE id_patient = ?
                """;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                long medecinId = resultSet.getLong("id_medecin_createur");
                Long medecin = resultSet.wasNull() ? null : medecinId;
                return Optional.of(new DossierMedical(
                        resultSet.getLong("id_dossier"),
                        resultSet.getString("numero_dossier"),
                        resultSet.getLong("id_patient"),
                        medecin,
                        resultSet.getString("notes_generales"),
                        toLocalDateTime(resultSet.getTimestamp("date_creation")),
                        toLocalDateTime(resultSet.getTimestamp("date_derniere_mise_a_jour"))
                ));
            }
        }
    }

    @Override
    public void enregistrerDossierMedical(DossierMedical dossier) throws SQLException {
        String sql = """
                INSERT INTO dossiers_medicaux (numero_dossier, id_patient, id_medecin_createur, notes_generales)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    id_medecin_createur = VALUES(id_medecin_createur),
                    notes_generales = VALUES(notes_generales)
                """;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, dossier.getNumeroDossier());
            statement.setLong(2, dossier.getIdPatient());
            setNullableLong(statement, 3, dossier.getIdMedecinCreateur());
            statement.setString(4, dossier.getNotesGenerales());
            statement.executeUpdate();
        }
    }

    @Override
    public List<Antecedent> listerAntecedents(long idPatient) throws SQLException {
        String sql = """
                SELECT a.id_antecedent, a.code, a.type, a.libelle, a.description, a.priorite,
                       a.actif, pa.date_ajout, pa.commentaire
                FROM patient_antecedents pa
                JOIN antecedents a ON a.id_antecedent = pa.id_antecedent
                WHERE pa.id_patient = ?
                ORDER BY a.priorite, a.libelle
                """;
        List<Antecedent> antecedents = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Antecedent antecedent = new Antecedent(
                            resultSet.getLong("id_antecedent"),
                            resultSet.getString("code"),
                            resultSet.getString("type"),
                            resultSet.getString("libelle"),
                            resultSet.getString("description"),
                            resultSet.getString("priorite"),
                            resultSet.getBoolean("actif")
                    );
                    antecedent.setDateAjout(toLocalDateTime(resultSet.getTimestamp("date_ajout")));
                    antecedent.setCommentaire(resultSet.getString("commentaire"));
                    antecedents.add(antecedent);
                }
            }
        }
        return antecedents;
    }

    @Override
    public void ajouterAntecedent(long idPatient, long idAntecedent, String commentaire) throws SQLException {
        String sql = """
                INSERT INTO patient_antecedents (id_patient, id_antecedent, commentaire)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE commentaire = ?
                """;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            statement.setLong(2, idAntecedent);
            statement.setString(3, commentaire);
            statement.setString(4, commentaire);
            statement.executeUpdate();
        }
    }

    @Override
    public boolean retirerAntecedent(long idPatient, long idAntecedent) throws SQLException {
        String sql = "DELETE FROM patient_antecedents WHERE id_patient = ? AND id_antecedent = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idPatient);
            statement.setLong(2, idAntecedent);
            return statement.executeUpdate() > 0;
        }
    }

    private PatientDTO mapPatient(ResultSet resultSet) throws SQLException {
        PatientDTO patient = new PatientDTO();
        patient.setIdPatient(resultSet.getLong("id_patient"));
        long utilisateurId = resultSet.getLong("id_utilisateur");
        patient.setIdUtilisateur(resultSet.wasNull() ? null : utilisateurId);
        patient.setNom(resultSet.getString("nom"));
        patient.setPrenom(resultSet.getString("prenom"));
        int age = resultSet.getInt("age");
        patient.setAge(resultSet.wasNull() ? null : age);
        Date dateNaissance = resultSet.getDate("date_naissance");
        patient.setDateNaissance(dateNaissance == null ? null : dateNaissance.toLocalDate());
        patient.setSexe(resultSet.getString("sexe"));
        patient.setCin(resultSet.getString("cin"));
        patient.setTelephone(resultSet.getString("telephone"));
        patient.setEmail(resultSet.getString("email"));
        patient.setAdresse(resultSet.getString("adresse"));
        patient.setProfession(resultSet.getString("profession"));
        patient.setGroupeSanguin(resultSet.getString("groupe_sanguin"));
        patient.setMutuelle(resultSet.getString("mutuelle"));
        patient.setNumeroAssurance(resultSet.getString("numero_assurance"));
        patient.setContactUrgenceNom(resultSet.getString("contact_urgence_nom"));
        patient.setContactUrgenceTelephone(resultSet.getString("contact_urgence_telephone"));
        patient.setArchive(resultSet.getBoolean("archive"));
        patient.setDateArchivage(toLocalDateTime(resultSet.getTimestamp("date_archivage")));
        return patient;
    }

    private void binderPatient(PreparedStatement statement, PatientDTO patient, int startIndex)
            throws SQLException {
        setNullableLong(statement, startIndex, patient.getIdUtilisateur());
        statement.setString(startIndex + 1, patient.getNom());
        statement.setString(startIndex + 2, patient.getPrenom());
        if (patient.getAge() == null) {
            statement.setNull(startIndex + 3, Types.INTEGER);
        } else {
            statement.setInt(startIndex + 3, patient.getAge());
        }
        if (patient.getDateNaissance() == null) {
            statement.setNull(startIndex + 4, Types.DATE);
        } else {
            statement.setDate(startIndex + 4, Date.valueOf(patient.getDateNaissance()));
        }
        statement.setString(startIndex + 5, patient.getSexe());
        statement.setString(startIndex + 6, patient.getCin());
        statement.setString(startIndex + 7, patient.getTelephone());
        statement.setString(startIndex + 8, patient.getEmail());
        statement.setString(startIndex + 9, patient.getAdresse());
        statement.setString(startIndex + 10, patient.getProfession());
        statement.setString(startIndex + 11, patient.getGroupeSanguin() == null
                ? "INCONNU" : patient.getGroupeSanguin());
        statement.setString(startIndex + 12, patient.getMutuelle());
        statement.setString(startIndex + 13, patient.getNumeroAssurance());
        statement.setString(startIndex + 14, patient.getContactUrgenceNom());
        statement.setString(startIndex + 15, patient.getContactUrgenceTelephone());
    }

    private void setNullableLong(PreparedStatement statement, int index, Long value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.BIGINT);
        } else {
            statement.setLong(index, value);
        }
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
