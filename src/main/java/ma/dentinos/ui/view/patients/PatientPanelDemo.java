package ma.dentinos.ui.view.patients;

import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;
import ma.dentinos.service.api.PatientService;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Lance une démonstration locale du panneau, sans connexion ni écriture MySQL. */
public final class PatientPanelDemo {

    private PatientPanelDemo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DemoPatientService service = new DemoPatientService();
            JFrame frame = new JFrame("Dentinos — Démonstration Patients (données locales)");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new PatientPanel(service));
            frame.setSize(1100, 720);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /** Service en mémoire destiné uniquement à prévisualiser l'interface. */
    private static final class DemoPatientService implements PatientService {
        private final Map<Integer, PatientDTO> patients = new LinkedHashMap<>();
        private final Map<Integer, DossierMedical> dossiers = new LinkedHashMap<>();
        private final Map<Integer, List<Antecedent>> antecedents = new LinkedHashMap<>();
        private int nextPatientId = 3;

        private DemoPatientService() {
            PatientDTO sara = new PatientDTO(1, "Alami", "Sara", "0611000001", "PA001001");
            sara.setEmail("sara.alami@example.ma");
            sara.setAdresse("Casablanca");
            sara.setDateNaissance(LocalDate.of(2006, 4, 12));
            sara.setAge(20);
            sara.setSexe("Femme");
            sara.setGroupeSanguin("A_POSITIF");
            patients.put(1, sara);

            PatientDTO youssef = new PatientDTO(2, "Badri", "Youssef", "0611000002", "PA001002");
            youssef.setEmail("youssef.badri@example.ma");
            youssef.setAdresse("Rabat");
            youssef.setDateNaissance(LocalDate.of(2004, 2, 18));
            youssef.setAge(22);
            youssef.setSexe("Homme");
            youssef.setGroupeSanguin("O_POSITIF");
            patients.put(2, youssef);

            DossierMedical dossier = new DossierMedical();
            dossier.setIdPatient(1);
            dossier.setNumeroDossier("DM-00000001");
            dossier.setNotesGenerales("Données de démonstration.");
            dossier.setDateCreation(LocalDateTime.now());
            dossiers.put(1, dossier);

            Antecedent antecedent = new Antecedent(1, "ALLERGIE_DEMO", "ALLERGIE",
                    "Allergie de démonstration", "Exemple local", "MOYENNE", true);
            antecedent.setCommentaire("Exemple affiché dans la prévisualisation.");
            antecedents.put(1, new ArrayList<>(List.of(antecedent)));
        }

        @Override
        public List<PatientDTO> rechercherPatients(String critere) {
            String terme = critere == null ? "" : critere.trim().toLowerCase(Locale.ROOT);
            return patients.values().stream().filter(patient -> !patient.isArchive())
                    .filter(patient -> terme.isEmpty()
                            || contient(patient.getNom(), terme)
                            || contient(patient.getPrenom(), terme)
                            || contient(patient.getTelephone(), terme)
                            || contient(patient.getCin(), terme))
                    .toList();
        }

        @Override
        public PatientDTO consulterPatient(int id) {
            return patients.get(id);
        }

        @Override
        public boolean existePatient(int id) {
            return patients.containsKey(id);
        }

        @Override
        public List<PatientDTO> listerPatients() {
            return rechercherPatients("");
        }

        @Override
        public long ajouterPatient(PatientDTO patient) {
            int id = nextPatientId++;
            patient.setIdPatient(id);
            patients.put(id, patient);
            return id;
        }

        @Override
        public boolean modifierPatient(PatientDTO patient) {
            if (!patients.containsKey((int) patient.getIdPatient())) return false;
            patients.put((int) patient.getIdPatient(), patient);
            return true;
        }

        @Override
        public boolean archiverPatient(int id) {
            PatientDTO patient = patients.get(id);
            if (patient == null || patient.isArchive()) return false;
            patient.setArchive(true);
            patient.setDateArchivage(LocalDateTime.now());
            return true;
        }

        @Override
        public DossierMedical consulterDossierMedical(int idPatient) {
            return dossiers.get(idPatient);
        }

        @Override
        public void enregistrerDossierMedical(DossierMedical dossier) {
            dossiers.put((int) dossier.getIdPatient(), dossier);
        }

        @Override
        public List<Antecedent> listerAntecedents(int idPatient) {
            return new ArrayList<>(antecedents.getOrDefault(idPatient, List.of()));
        }

        @Override
        public void ajouterAntecedent(int idPatient, int idAntecedent, String commentaire) {
            Antecedent antecedent = new Antecedent(idAntecedent,
                    "DEMO-" + idAntecedent, "AUTRE", "Antécédent " + idAntecedent,
                    "Créé dans la démonstration locale", "MOYENNE", true);
            antecedent.setDateAjout(LocalDateTime.now());
            antecedent.setCommentaire(commentaire);
            antecedents.computeIfAbsent(idPatient, ignored -> new ArrayList<>()).removeIf(
                    existing -> existing.getIdAntecedent() == idAntecedent);
            antecedents.computeIfAbsent(idPatient, ignored -> new ArrayList<>()).add(antecedent);
        }

        @Override
        public boolean retirerAntecedent(int idPatient, int idAntecedent) {
            List<Antecedent> liste = antecedents.get(idPatient);
            return liste != null && liste.removeIf(
                    antecedent -> antecedent.getIdAntecedent() == idAntecedent);
        }

        private boolean contient(String valeur, String terme) {
            return valeur != null && valeur.toLowerCase(Locale.ROOT).contains(terme);
        }
    }
}
