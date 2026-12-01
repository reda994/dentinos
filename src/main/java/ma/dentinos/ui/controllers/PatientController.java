package ma.dentinos.ui.controllers;

import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;
import ma.dentinos.service.api.PatientService;
import ma.dentinos.ui.model.PatientTableModel;

import java.util.List;
import java.util.Objects;

/** Contrôleur du module patients : orchestre l'interface, le modèle de tableau et le service. */
public class PatientController {

    private final PatientService patientService;
    private final PatientTableModel tableModel;

    public PatientController(PatientService patientService, PatientTableModel tableModel) {
        this.patientService = Objects.requireNonNull(patientService, "patientService obligatoire");
        this.tableModel = Objects.requireNonNull(tableModel, "tableModel obligatoire");
    }

    /** Charge les patients actifs dans le modèle du tableau. */
    public void chargerPatients() {
        tableModel.setPatients(patientService.listerPatients());
    }

    /** Recherche des patients actifs et remplace les lignes affichées. */
    public void rechercherPatients(String critere) {
        tableModel.setPatients(patientService.rechercherPatients(critere));
    }

    /** Ajoute le patient via le service puis l'ajoute au modèle visuel. */
    public PatientDTO ajouterPatient(PatientDTO patient) {
        long id = patientService.ajouterPatient(patient);
        patient.setIdPatient(id);
        chargerPatients();
        return patient;
    }

    /** Modifie le patient en base puis recharge la liste active. */
    public boolean modifierPatient(PatientDTO patient) {
        boolean modifie = patientService.modifierPatient(patient);
        if (modifie) {
            chargerPatients();
        }
        return modifie;
    }

    /** Archive le patient ; une réussite le retire de la liste active affichée. */
    public boolean archiverPatient(int idPatient) {
        boolean archive = patientService.archiverPatient(idPatient);
        if (archive) {
            chargerPatients();
        }
        return archive;
    }

    /** Retourne les détails administratifs du patient sélectionné. */
    public PatientDTO consulterPatient(int idPatient) {
        return patientService.consulterPatient(idPatient);
    }

    /** Retourne le dossier médical associé, s'il existe. */
    public DossierMedical consulterDossierMedical(int idPatient) {
        return patientService.consulterDossierMedical(idPatient);
    }

    /** Retourne les antécédents associés au patient. */
    public List<Antecedent> listerAntecedents(int idPatient) {
        return patientService.listerAntecedents(idPatient);
    }

    /** Enregistre les informations du dossier médical via le service. */
    public void enregistrerDossierMedical(DossierMedical dossier) {
        patientService.enregistrerDossierMedical(dossier);
    }

    /** Associe un antécédent au patient via le service. */
    public void ajouterAntecedent(int idPatient, int idAntecedent, String commentaire) {
        patientService.ajouterAntecedent(idPatient, idAntecedent, commentaire);
    }

    /** Retire l'association d'un antécédent du patient via le service. */
    public boolean retirerAntecedent(int idPatient, int idAntecedent) {
        return patientService.retirerAntecedent(idPatient, idAntecedent);
    }

    /** Retourne le DTO correspondant à une ligne du modèle Swing. */
    public PatientDTO getPatientAt(int modelRow) {
        return tableModel.getPatientAt(modelRow);
    }
}
