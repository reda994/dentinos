package ma.dentinos.service.impl;

import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;
import ma.dentinos.repository.api.PatientRepository;
import ma.dentinos.service.api.PatientService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Objects;

/** Implémentation métier du module patients. */
public class PatientServiceImpl implements PatientService {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String TELEPHONE_REGEX = "^[+0-9() .-]+$";

    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = Objects.requireNonNull(patientRepository, "patientRepository obligatoire");
    }

    @Override
    public List<PatientDTO> rechercherPatients(String critere) {
        return execute(() -> patientRepository.rechercher(critere));
    }

    @Override
    public PatientDTO consulterPatient(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant du patient doit être positif.");
        }
        return execute(() -> patientRepository.trouverParId(id).orElse(null));
    }

    @Override
    public boolean existePatient(int id) {
        return id > 0 && execute(() -> patientRepository.existe(id));
    }

    @Override
    public List<PatientDTO> listerPatients() {
        return execute(patientRepository::listerActifs);
    }

    @Override
    public long ajouterPatient(PatientDTO patient) {
        validerPatient(patient, true);
        verifierUnicite(patient);
        patient.setArchive(false);
        patient.setDateArchivage(null);
        return execute(() -> patientRepository.ajouter(patient));
    }

    @Override
    public boolean modifierPatient(PatientDTO patient) {
        validerPatient(patient, false);
        verifierUnicite(patient);
        return execute(() -> patientRepository.modifier(patient));
    }

    @Override
    public boolean archiverPatient(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant du patient doit être positif.");
        }
        return execute(() -> patientRepository.archiver(id));
    }

    @Override
    public DossierMedical consulterDossierMedical(int idPatient) {
        validerIdentifiant(idPatient, "patient");
        return execute(() -> patientRepository.trouverDossierMedical(idPatient).orElse(null));
    }

    @Override
    public void enregistrerDossierMedical(DossierMedical dossier) {
        Objects.requireNonNull(dossier, "Le dossier médical est obligatoire.");
        validerIdentifiant(dossier.getIdPatient(), "patient");
        if (dossier.getNumeroDossier() == null || dossier.getNumeroDossier().isBlank()) {
            throw new IllegalArgumentException("Le numéro du dossier médical est obligatoire.");
        }
        dossier.setNumeroDossier(dossier.getNumeroDossier().trim());
        execute(() -> {
            patientRepository.enregistrerDossierMedical(dossier);
            return null;
        });
    }

    @Override
    public List<Antecedent> listerAntecedents(int idPatient) {
        validerIdentifiant(idPatient, "patient");
        return execute(() -> patientRepository.listerAntecedents(idPatient));
    }

    @Override
    public void ajouterAntecedent(int idPatient, int idAntecedent, String commentaire) {
        validerIdentifiant(idPatient, "patient");
        validerIdentifiant(idAntecedent, "antécédent");
        String commentaireNettoye = commentaire == null ? null : commentaire.trim();
        execute(() -> {
            patientRepository.ajouterAntecedent(idPatient, idAntecedent, commentaireNettoye);
            return null;
        });
    }

    @Override
    public boolean retirerAntecedent(int idPatient, int idAntecedent) {
        validerIdentifiant(idPatient, "patient");
        validerIdentifiant(idAntecedent, "antécédent");
        return execute(() -> patientRepository.retirerAntecedent(idPatient, idAntecedent));
    }

    private void validerPatient(PatientDTO patient, boolean creation) {
        Objects.requireNonNull(patient, "Les données du patient sont obligatoires.");
        if (!creation && patient.getIdPatient() <= 0) {
            throw new IllegalArgumentException("L'identifiant du patient doit être positif.");
        }

        patient.setNom(normaliser(patient.getNom()));
        patient.setPrenom(normaliser(patient.getPrenom()));
        patient.setTelephone(normaliser(patient.getTelephone()));
        patient.setCin(normaliser(patient.getCin()));
        patient.setEmail(normaliser(patient.getEmail()));
        patient.setAdresse(normaliser(patient.getAdresse()));
        patient.setProfession(normaliser(patient.getProfession()));
        patient.setSexe(normaliser(patient.getSexe()));
        patient.setMutuelle(normaliser(patient.getMutuelle()));
        patient.setNumeroAssurance(normaliser(patient.getNumeroAssurance()));
        patient.setContactUrgenceNom(normaliser(patient.getContactUrgenceNom()));
        patient.setContactUrgenceTelephone(normaliser(patient.getContactUrgenceTelephone()));

        if (patient.getNom() == null || patient.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du patient est obligatoire.");
        }
        if (patient.getPrenom() == null || patient.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom du patient est obligatoire.");
        }
        if (patient.getDateNaissance() != null && patient.getDateNaissance().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance ne peut pas être dans le futur.");
        }
        if (patient.getDateNaissance() != null) {
            int ageCalcule = Period.between(patient.getDateNaissance(), LocalDate.now()).getYears();
            if (patient.getAge() != null && patient.getAge() != ageCalcule) {
                throw new IllegalArgumentException("L'âge ne correspond pas à la date de naissance.");
            }
            patient.setAge(ageCalcule);
        }
        if (patient.getAge() != null && (patient.getAge() < 0 || patient.getAge() > 130)) {
            throw new IllegalArgumentException("L'âge doit être compris entre 0 et 130 ans.");
        }
        if (patient.getTelephone() != null && !patient.getTelephone().isBlank()) {
            if (!patient.getTelephone().matches(TELEPHONE_REGEX)
                    || patient.getTelephone().replaceAll("\\D", "").length() < 8
                    || patient.getTelephone().replaceAll("\\D", "").length() > 15) {
                throw new IllegalArgumentException("Le format du téléphone est invalide.");
            }
        }
        if (patient.getContactUrgenceTelephone() != null
                && !patient.getContactUrgenceTelephone().isBlank()) {
            String telephoneUrgence = patient.getContactUrgenceTelephone();
            if (!telephoneUrgence.matches(TELEPHONE_REGEX)
                    || telephoneUrgence.replaceAll("\\D", "").length() < 8
                    || telephoneUrgence.replaceAll("\\D", "").length() > 15) {
                throw new IllegalArgumentException("Le format du téléphone d'urgence est invalide.");
            }
        }
        if (patient.getEmail() != null && !patient.getEmail().isBlank()
                && !patient.getEmail().matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Le format de l'adresse e-mail est invalide.");
        }
        if (patient.getGroupeSanguin() == null || patient.getGroupeSanguin().isBlank()) {
            patient.setGroupeSanguin("INCONNU");
        } else {
            patient.setGroupeSanguin(patient.getGroupeSanguin().trim().toUpperCase());
            if (!List.of("A_POSITIF", "A_NEGATIF", "B_POSITIF", "B_NEGATIF",
                    "AB_POSITIF", "AB_NEGATIF", "O_POSITIF", "O_NEGATIF", "INCONNU")
                    .contains(patient.getGroupeSanguin())) {
                throw new IllegalArgumentException("Le groupe sanguin n'est pas reconnu.");
            }
        }
        if (patient.getSexe() != null && !patient.getSexe().isBlank()
                && !List.of("Homme", "Femme").contains(patient.getSexe())) {
            throw new IllegalArgumentException("Le sexe doit être Homme ou Femme.");
        }
    }

    private void verifierUnicite(PatientDTO patient) {
        long idExclu = patient.getIdPatient();
        boolean cinDuplique = patient.getCin() != null
                && execute(() -> patientRepository.cinExiste(patient.getCin(), idExclu));
        if (cinDuplique) {
            throw new IllegalArgumentException("Un patient utilise déjà ce CIN.");
        }
        boolean emailDuplique = patient.getEmail() != null
                && execute(() -> patientRepository.emailExiste(patient.getEmail(), idExclu));
        if (emailDuplique) {
            throw new IllegalArgumentException("Un patient utilise déjà cette adresse e-mail.");
        }
    }

    private String normaliser(String valeur) {
        return valeur == null ? null : valeur.trim();
    }

    private void validerIdentifiant(long id, String type) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant du " + type + " doit être positif.");
        }
    }

    private <T> T execute(SqlOperation<T> operation) {
        try {
            return operation.execute();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur lors de l'accès aux données des patients.", exception);
        }
    }

    @FunctionalInterface
    private interface SqlOperation<T> {
        T execute() throws SQLException;
    }
}
