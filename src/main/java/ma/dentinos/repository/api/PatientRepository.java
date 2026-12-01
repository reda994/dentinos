package ma.dentinos.repository.api;

import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Contrat de persistance pour les patients et leurs données médicales. */
public interface PatientRepository {

    /** Retourne les patients actifs correspondant au critère (nom, prénom, téléphone ou CIN). */
    List<PatientDTO> rechercher(String critere) throws SQLException;

    /** Retourne tous les patients actifs. */
    List<PatientDTO> listerActifs() throws SQLException;

    /** Recherche la fiche complète, y compris si le patient est archivé. */
    Optional<PatientDTO> trouverParId(long idPatient) throws SQLException;

    /** Enregistre un patient et retourne son identifiant généré. */
    long ajouter(PatientDTO patient) throws SQLException;

    /** Met à jour les données administratives d'un patient existant. */
    boolean modifier(PatientDTO patient) throws SQLException;

    /** Indique si un patient existe, qu'il soit actif ou archivé. */
    boolean existe(long idPatient) throws SQLException;

    /** Vérifie si un CIN est déjà utilisé par un autre patient. */
    boolean cinExiste(String cin, long idPatientExclu) throws SQLException;

    /** Vérifie si un courriel est déjà utilisé par un autre patient. */
    boolean emailExiste(String email, long idPatientExclu) throws SQLException;

    /** Archive logiquement un patient en conservant sa fiche et ses relations. */
    boolean archiver(long idPatient) throws SQLException;

    /** Recherche le dossier médical d'un patient. */
    Optional<DossierMedical> trouverDossierMedical(long idPatient) throws SQLException;

    /** Crée ou met à jour le dossier médical d'un patient. */
    void enregistrerDossierMedical(DossierMedical dossier) throws SQLException;

    /** Retourne les antécédents associés au dossier d'un patient. */
    List<Antecedent> listerAntecedents(long idPatient) throws SQLException;

    /** Associe un antécédent existant au patient avec un commentaire facultatif. */
    void ajouterAntecedent(long idPatient, long idAntecedent, String commentaire) throws SQLException;

    /** Retire l'association patient-antécédent sans supprimer le référentiel. */
    boolean retirerAntecedent(long idPatient, long idAntecedent) throws SQLException;
}
