package ma.dentinos.service.api;

import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;

import java.util.List;

/** Contrat métier de gestion des patients, de leur dossier et de leurs antécédents. */
public interface PatientService {

    /**
     * Recherche les patients actifs par nom, prénom, téléphone ou CIN.
     * Cette méthode constitue l'API stable destinée notamment à l'Agenda et à Finance.
     */
    List<PatientDTO> rechercherPatients(String critere);

    /**
     * Retourne la fiche complète du patient, ou {@code null} si son identifiant n'existe pas.
     * Cette méthode constitue l'API stable destinée notamment à l'Agenda et à Finance.
     */
    PatientDTO consulterPatient(int id);

    /**
     * Indique si un patient existe, qu'il soit actif ou archivé.
     * Cette méthode constitue l'API stable destinée notamment à l'Agenda et à Finance.
     */
    boolean existePatient(int id);

    /** Retourne la liste des patients actifs. */
    List<PatientDTO> listerPatients();

    /** Valide et enregistre un nouveau patient, puis retourne son identifiant. */
    long ajouterPatient(PatientDTO patient);

    /** Valide et met à jour un patient actif ; retourne {@code false} si aucun patient n'est modifié. */
    boolean modifierPatient(PatientDTO patient);

    /** Archive logiquement le patient sans supprimer sa fiche ni ses données liées. */
    boolean archiverPatient(int id);

    /** Consulte le dossier médical d'un patient, ou {@code null} s'il n'existe pas encore. */
    DossierMedical consulterDossierMedical(int idPatient);

    /** Enregistre ou met à jour le dossier médical du patient. */
    void enregistrerDossierMedical(DossierMedical dossier);

    /** Retourne les antécédents associés au patient. */
    List<Antecedent> listerAntecedents(int idPatient);

    /** Associe un antécédent existant au patient. */
    void ajouterAntecedent(int idPatient, int idAntecedent, String commentaire);

    /** Retire l'association entre le patient et l'antécédent. */
    boolean retirerAntecedent(int idPatient, int idAntecedent);
}
