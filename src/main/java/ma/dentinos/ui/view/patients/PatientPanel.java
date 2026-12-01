package ma.dentinos.ui.view.patients;

import ma.dentinos.domain.entities.Antecedent;
import ma.dentinos.domain.entities.DossierMedical;
import ma.dentinos.dto.PatientDTO;
import ma.dentinos.service.api.PatientService;
import ma.dentinos.ui.controllers.PatientController;
import ma.dentinos.ui.model.PatientTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Consumer;

/** Interface Swing du module patients. Les opérations passent par le contrôleur. */
public class PatientPanel extends JPanel {

    private final PatientTableModel tableModel = new PatientTableModel();
    private final PatientController controller;
    private final JTable table = new JTable(tableModel);
    private final JTextField rechercheField = new JTextField(24);

    public PatientPanel(PatientService patientService) {
        super(new BorderLayout(8, 8));
        controller = new PatientController(patientService, tableModel);
        construireInterface();
        chargerPatients();
    }

    private void construireInterface() {
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel barreRecherche = new JPanel(new FlowLayout(FlowLayout.LEADING));
        barreRecherche.add(new JLabel("Rechercher (nom, prénom, téléphone, CIN) :"));
        barreRecherche.add(rechercheField);
        JButton rechercher = new JButton("Rechercher");
        rechercher.addActionListener(event -> executer(controller::rechercherPatients,
                rechercheField.getText()));
        rechercheField.addActionListener(event -> rechercher.doClick());
        barreRecherche.add(rechercher);
        JButton tous = new JButton("Tous les patients");
        tous.addActionListener(event -> chargerPatients());
        barreRecherche.add(tous);
        add(barreRecherche, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        JButton ajouter = new JButton("Ajouter");
        ajouter.addActionListener(event -> ouvrirFormulaire(null));
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(event -> {
            PatientDTO patient = patientSelectionne();
            if (patient != null) ouvrirFormulaire(patient);
        });
        JButton fiche = new JButton("Fiche / dossier médical");
        fiche.addActionListener(event -> {
            PatientDTO patient = patientSelectionne();
            if (patient != null) afficherFiche(patient);
        });
        JButton archiver = new JButton("Archiver");
        archiver.addActionListener(event -> archiverSelection());
        actions.add(ajouter);
        actions.add(modifier);
        actions.add(fiche);
        actions.add(archiver);
        add(actions, BorderLayout.SOUTH);
    }

    private void chargerPatients() {
        executer(ignored -> controller.chargerPatients(), "");
    }

    private PatientDTO patientSelectionne() {
        int selectedViewRow = table.getSelectedRow();
        if (selectedViewRow < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un patient.",
                    "Aucun patient sélectionné", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedViewRow);
        return controller.getPatientAt(modelRow);
    }

    private void ouvrirFormulaire(PatientDTO patientExistant) {
        PatientForm form = new PatientForm(patientExistant);
        int option = JOptionPane.showConfirmDialog(this, form,
                patientExistant == null ? "Ajouter un patient" : "Modifier le patient",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) return;
        try {
            PatientDTO patient = form.toDto(patientExistant);
            if (patientExistant == null) {
                controller.ajouterPatient(patient);
            } else {
                controller.modifierPatient(patient);
            }
            JOptionPane.showMessageDialog(this, "Les informations du patient ont été enregistrées.");
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    private void archiverSelection() {
        PatientDTO patient = patientSelectionne();
        if (patient == null) return;
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Archiver " + patient.getPrenom() + " " + patient.getNom() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) return;
        try {
            if (controller.archiverPatient(Math.toIntExact(patient.getIdPatient()))) {
                JOptionPane.showMessageDialog(this, "Patient archivé.");
            }
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    private void afficherFiche(PatientDTO patient) {
        try {
            int id = Math.toIntExact(patient.getIdPatient());
            PatientDTO fiche = controller.consulterPatient(id);
            if (fiche == null) {
                JOptionPane.showMessageDialog(this, "Ce patient n'existe plus.");
                chargerPatients();
                return;
            }
            DossierMedical dossier = controller.consulterDossierMedical(id);
            List<Antecedent> antecedents = controller.listerAntecedents(id);
            ouvrirDialogueFiche(fiche, dossier, antecedents);
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    private void ouvrirDialogueFiche(PatientDTO patient, DossierMedical dossier,
                                     List<Antecedent> antecedents) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner,
                "Fiche patient — " + patient.getPrenom() + " " + patient.getNom(),
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.add(new JScrollPane(new JTextArea(resumerPatient(patient), 8, 50) {{
            setEditable(false);
            setLineWrap(true);
            setWrapStyleWord(true);
        }}), BorderLayout.NORTH);

        JTextArea notes = new JTextArea(dossier == null || dossier.getNotesGenerales() == null
                ? "" : dossier.getNotesGenerales(), 8, 50);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        JPanel dossierPanel = new JPanel(new BorderLayout(5, 5));
        dossierPanel.setBorder(BorderFactory.createTitledBorder("Notes du dossier médical"));
        dossierPanel.add(new JScrollPane(notes), BorderLayout.CENTER);
        JButton enregistrerDossier = new JButton("Enregistrer les notes");
        enregistrerDossier.addActionListener(event -> {
            try {
                DossierMedical maj = dossier == null ? new DossierMedical() : dossier;
                maj.setIdPatient(patient.getIdPatient());
                if (maj.getNumeroDossier() == null || maj.getNumeroDossier().isBlank()) {
                    maj.setNumeroDossier(String.format("DM-%08d", patient.getIdPatient()));
                }
                maj.setNotesGenerales(notes.getText().trim());
                controller.enregistrerDossierMedical(maj);
                JOptionPane.showMessageDialog(dialog, "Dossier médical enregistré.");
            } catch (RuntimeException exception) {
                afficherErreur(exception);
            }
        });
        dossierPanel.add(enregistrerDossier, BorderLayout.SOUTH);

        JTextArea antecedentsText = new JTextArea(resumerAntecedents(antecedents), 7, 50);
        antecedentsText.setEditable(false);
        antecedentsText.setLineWrap(true);
        antecedentsText.setWrapStyleWord(true);
        JPanel antecedentsPanel = new JPanel(new BorderLayout(5, 5));
        antecedentsPanel.setBorder(BorderFactory.createTitledBorder("Antécédents associés"));
        antecedentsPanel.add(new JScrollPane(antecedentsText), BorderLayout.CENTER);
        JPanel antecedentButtons = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        JButton ajouterAntecedent = new JButton("Associer un antécédent par ID");
        ajouterAntecedent.addActionListener(event -> ajouterAntecedent(dialog, patient));
        JButton retirerAntecedent = new JButton("Retirer une association par ID");
        retirerAntecedent.addActionListener(event -> retirerAntecedent(dialog, patient));
        antecedentButtons.add(ajouterAntecedent);
        antecedentButtons.add(retirerAntecedent);
        antecedentsPanel.add(antecedentButtons, BorderLayout.SOUTH);

        JPanel contenu = new JPanel(new GridLayout(2, 1, 8, 8));
        contenu.add(dossierPanel);
        contenu.add(antecedentsPanel);
        dialog.add(contenu, BorderLayout.CENTER);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(650, 600));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void ajouterAntecedent(JDialog parent, PatientDTO patient) {
        JTextField idField = new JTextField();
        JTextField commentaireField = new JTextField();
        JPanel formulaire = new JPanel(new GridLayout(0, 1, 4, 4));
        formulaire.add(new JLabel("Identifiant de l'antécédent existant :"));
        formulaire.add(idField);
        formulaire.add(new JLabel("Commentaire (facultatif) :"));
        formulaire.add(commentaireField);
        if (JOptionPane.showConfirmDialog(parent, formulaire, "Associer un antécédent",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            int idAntecedent = Integer.parseInt(idField.getText().trim());
            controller.ajouterAntecedent(Math.toIntExact(patient.getIdPatient()),
                    idAntecedent, commentaireField.getText());
            JOptionPane.showMessageDialog(parent, "Antécédent associé. Rouvrez la fiche pour actualiser.");
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    private void retirerAntecedent(JDialog parent, PatientDTO patient) {
        String input = JOptionPane.showInputDialog(parent,
                "Identifiant de l'antécédent à dissocier :", "Retirer un antécédent",
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            int idAntecedent = Integer.parseInt(input.trim());
            boolean retire = controller.retirerAntecedent(Math.toIntExact(patient.getIdPatient()), idAntecedent);
            JOptionPane.showMessageDialog(parent, retire ? "Association retirée." : "Association introuvable.");
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    private String resumerPatient(PatientDTO patient) {
        return "ID : " + patient.getIdPatient()
                + "\nNom : " + valeur(patient.getNom())
                + "\nPrénom : " + valeur(patient.getPrenom())
                + "\nDate de naissance : " + valeur(patient.getDateNaissance())
                + "\nÂge : " + valeur(patient.getAge())
                + "\nSexe : " + valeur(patient.getSexe())
                + "\nTéléphone : " + valeur(patient.getTelephone())
                + "\nE-mail : " + valeur(patient.getEmail())
                + "\nCIN : " + valeur(patient.getCin())
                + "\nAdresse : " + valeur(patient.getAdresse())
                + "\nProfession : " + valeur(patient.getProfession())
                + "\nGroupe sanguin : " + valeur(patient.getGroupeSanguin())
                + "\nMutuelle : " + valeur(patient.getMutuelle())
                + "\nN° assurance : " + valeur(patient.getNumeroAssurance())
                + "\nContact d'urgence : " + valeur(patient.getContactUrgenceNom())
                + "\nTéléphone d'urgence : " + valeur(patient.getContactUrgenceTelephone());
    }

    private String resumerAntecedents(List<Antecedent> antecedents) {
        if (antecedents.isEmpty()) return "Aucun antécédent associé.";
        StringBuilder texte = new StringBuilder();
        for (Antecedent antecedent : antecedents) {
            texte.append("ID ").append(antecedent.getIdAntecedent()).append(" — ")
                    .append(antecedent.getLibelle()).append(" (")
                    .append(antecedent.getType()).append(")");
            if (antecedent.getCommentaire() != null && !antecedent.getCommentaire().isBlank()) {
                texte.append(" — ").append(antecedent.getCommentaire());
            }
            texte.append('\n');
        }
        return texte.toString();
    }

    private String valeur(Object valeur) {
        return valeur == null ? "—" : valeur.toString();
    }

    private void afficherErreur(RuntimeException exception) {
        String message = exception.getMessage();
        JOptionPane.showMessageDialog(this, message == null ? "Une erreur est survenue." : message,
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private <T> void executer(Consumer<T> action, T argument) {
        try {
            action.accept(argument);
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    /** Petit formulaire de saisie sans accès direct à la persistance. */
    private static final class PatientForm extends JPanel {
        private final JTextField nom = new JTextField(24);
        private final JTextField prenom = new JTextField(24);
        private final JTextField naissance = new JTextField(24);
        private final JTextField telephone = new JTextField(24);
        private final JTextField email = new JTextField(24);
        private final JTextField cin = new JTextField(24);
        private final JTextField adresse = new JTextField(24);
        private final JTextField sexe = new JTextField(24);
        private final JTextField profession = new JTextField(24);
        private final JTextField groupeSanguin = new JTextField("INCONNU", 24);
        private final JTextField mutuelle = new JTextField(24);
        private final JTextField assurance = new JTextField(24);
        private final JTextField contactUrgence = new JTextField(24);
        private final JTextField telephoneUrgence = new JTextField(24);

        private PatientForm(PatientDTO patient) {
            super(new GridLayout(0, 2, 6, 5));
            ajouterChamp("Nom *", nom);
            ajouterChamp("Prénom *", prenom);
            ajouterChamp("Date de naissance (AAAA-MM-JJ)", naissance);
            ajouterChamp("Téléphone", telephone);
            ajouterChamp("E-mail", email);
            ajouterChamp("CIN", cin);
            ajouterChamp("Adresse", adresse);
            ajouterChamp("Sexe (Homme/Femme)", sexe);
            ajouterChamp("Profession", profession);
            ajouterChamp("Groupe sanguin", groupeSanguin);
            ajouterChamp("Mutuelle", mutuelle);
            ajouterChamp("N° assurance", assurance);
            ajouterChamp("Contact d'urgence", contactUrgence);
            ajouterChamp("Téléphone d'urgence", telephoneUrgence);
            if (patient != null) remplir(patient);
        }

        private void ajouterChamp(String libelle, JTextField champ) {
            add(new JLabel(libelle));
            add(champ);
        }

        private void remplir(PatientDTO patient) {
            nom.setText(valeurTexte(patient.getNom()));
            prenom.setText(valeurTexte(patient.getPrenom()));
            naissance.setText(patient.getDateNaissance() == null ? "" : patient.getDateNaissance().toString());
            telephone.setText(valeurTexte(patient.getTelephone()));
            email.setText(valeurTexte(patient.getEmail()));
            cin.setText(valeurTexte(patient.getCin()));
            adresse.setText(valeurTexte(patient.getAdresse()));
            sexe.setText(valeurTexte(patient.getSexe()));
            profession.setText(valeurTexte(patient.getProfession()));
            groupeSanguin.setText(valeurTexte(patient.getGroupeSanguin()));
            mutuelle.setText(valeurTexte(patient.getMutuelle()));
            assurance.setText(valeurTexte(patient.getNumeroAssurance()));
            contactUrgence.setText(valeurTexte(patient.getContactUrgenceNom()));
            telephoneUrgence.setText(valeurTexte(patient.getContactUrgenceTelephone()));
        }

        private PatientDTO toDto(PatientDTO existant) {
            PatientDTO dto = existant == null ? new PatientDTO() : existant;
            dto.setNom(nom.getText());
            dto.setPrenom(prenom.getText());
            String date = naissance.getText().trim();
            try {
                dto.setDateNaissance(date.isEmpty() ? null : LocalDate.parse(date));
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("La date doit respecter le format AAAA-MM-JJ.", exception);
            }
            dto.setTelephone(telephone.getText());
            dto.setEmail(email.getText());
            dto.setCin(cin.getText());
            dto.setAdresse(adresse.getText());
            dto.setSexe(sexe.getText());
            dto.setProfession(profession.getText());
            dto.setGroupeSanguin(groupeSanguin.getText());
            dto.setMutuelle(mutuelle.getText());
            dto.setNumeroAssurance(assurance.getText());
            dto.setContactUrgenceNom(contactUrgence.getText());
            dto.setContactUrgenceTelephone(telephoneUrgence.getText());
            return dto;
        }

        private static String valeurTexte(String valeur) {
            return valeur == null ? "" : valeur;
        }
    }
}
