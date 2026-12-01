package ma.dentinos.ui.view.planning;

import ma.dentinos.dto.RendezVousDTO;
import ma.dentinos.ui.controllers.RendezVousController;
import ma.dentinos.ui.model.RendezVousTableModel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Agenda autonome. Les listes de choix peuvent être alimentées ultérieurement par les contrats communs. */
public class AgendaPanel extends JPanel {
    public record ChoixPersonne(long id, String libelle) {
        @Override public String toString() { return libelle; }
    }

    private final RendezVousController controller;
    private final RendezVousTableModel model = new RendezVousTableModel();
    private final JTable table = new JTable(model);
    private final JTextField dateDebut = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField dateFin = new JTextField(LocalDate.now().plusDays(7).toString(), 10);
    private final JComboBox<ChoixPersonne> patients = new JComboBox<>();
    private final JComboBox<ChoixPersonne> medecins = new JComboBox<>();

    public AgendaPanel(RendezVousController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        JPanel barre = new JPanel();
        barre.add(new JLabel("Du")); barre.add(dateDebut); barre.add(new JLabel("au")); barre.add(dateFin);
        JButton afficher = new JButton("Afficher planning");
        JButton ajouter = new JButton("Nouveau");
        JButton modifier = new JButton("Modifier");
        JButton confirmer = new JButton("Confirmer");
        JButton annuler = new JButton("Annuler");
        JButton terminer = new JButton("Terminer");
        barre.add(afficher); barre.add(ajouter); barre.add(modifier); barre.add(confirmer);
        barre.add(annuler); barre.add(terminer);
        add(barre, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        afficher.addActionListener(e -> refresh());
        ajouter.addActionListener(e -> ouvrirFormulaire(null));
        modifier.addActionListener(e -> { RendezVousDTO d = selection(); if (d != null) ouvrirFormulaire(d); });
        confirmer.addActionListener(e -> changerStatut("CONFIRME"));
        annuler.addActionListener(e -> annulerSelection());
        terminer.addActionListener(e -> changerStatut("TERMINE"));
        refresh();
    }

    /** Point d'alimentation futur pour PatientRepository ou un adaptateur commun. */
    public void definirPatients(List<ChoixPersonne> choix) { remplir(patients, choix); }
    /** Point d'alimentation futur pour UserRepository filtré sur le rôle MEDECIN. */
    public void definirMedecins(List<ChoixPersonne> choix) { remplir(medecins, choix); }
    private void remplir(JComboBox<ChoixPersonne> combo, List<ChoixPersonne> choix) {
        combo.removeAllItems(); if (choix != null) choix.forEach(combo::addItem);
    }

    private void refresh() {
        try {
            LocalDate debut = LocalDate.parse(dateDebut.getText().trim());
            LocalDate fin = LocalDate.parse(dateFin.getText().trim());
            if (fin.isBefore(debut)) throw new IllegalArgumentException("La fin du planning doit suivre son début.");
            model.setRendezVous(controller.planning(debut, fin));
        } catch (Exception e) { erreur(e); }
    }

    private void ouvrirFormulaire(RendezVousDTO existant) {
        JComboBox<ChoixPersonne> patient = copie(patients), medecin = copie(medecins);
        JTextField patientId = new JTextField(existant == null || existant.patientId == null ? "" : existant.patientId.toString(), 8);
        JTextField medecinId = new JTextField(existant == null || existant.medecinId == null ? "" : existant.medecinId.toString(), 8);
        JTextField date = new JTextField(existant == null ? LocalDate.now().toString() : existant.dateRdv.toString(), 10);
        JTextField debut = new JTextField(existant == null ? "09:00" : existant.heureDebut.toString(), 5);
        JTextField fin = new JTextField(existant == null ? "09:30" : existant.heureFin.toString(), 5);
        JTextField motif = new JTextField(existant == null || existant.motif == null ? "" : existant.motif, 18);
        JTextField notes = new JTextField(existant == null || existant.notes == null ? "" : existant.notes, 18);
        synchroniserChoix(patient, patientId); synchroniserChoix(medecin, medecinId);
        patient.addActionListener(e -> copierId(patient, patientId));
        medecin.addActionListener(e -> copierId(medecin, medecinId));
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 5));
        form.add(new JLabel("Patient (choix futur)")); form.add(patient);
        form.add(new JLabel("ID patient")); form.add(patientId);
        form.add(new JLabel("Médecin (choix futur)")); form.add(medecin);
        form.add(new JLabel("ID médecin")); form.add(medecinId);
        form.add(new JLabel("Date AAAA-MM-JJ")); form.add(date);
        form.add(new JLabel("Début HH:MM")); form.add(debut);
        form.add(new JLabel("Fin HH:MM")); form.add(fin);
        form.add(new JLabel("Motif")); form.add(motif);
        form.add(new JLabel("Notes")); form.add(notes);
        if (JOptionPane.showConfirmDialog(this, form, existant == null ? "Nouveau rendez-vous" : "Modifier le rendez-vous", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            RendezVousDTO dto = existant == null ? new RendezVousDTO() : existant;
            dto.setPatientId(Long.valueOf(patientId.getText().trim()));
            dto.setMedecinId(Long.valueOf(medecinId.getText().trim()));
            dto.setDateRdv(LocalDate.parse(date.getText().trim()));
            dto.setHeureDebut(LocalTime.parse(debut.getText().trim()));
            dto.setHeureFin(LocalTime.parse(fin.getText().trim()));
            dto.setMotif(motif.getText().trim()); dto.setNotes(notes.getText().trim());
            if (existant == null) controller.ajouter(dto); else controller.modifier(dto);
            refresh();
        } catch (Exception e) { erreur(e); }
    }

    private JComboBox<ChoixPersonne> copie(JComboBox<ChoixPersonne> source) {
        JComboBox<ChoixPersonne> copie = new JComboBox<>();
        for (int i = 0; i < source.getItemCount(); i++) copie.addItem(source.getItemAt(i));
        return copie;
    }
    private void synchroniserChoix(JComboBox<ChoixPersonne> combo, JTextField id) {
        String actuel = id.getText().trim();
        for (int i = 0; i < combo.getItemCount(); i++) if (Long.toString(combo.getItemAt(i).id()).equals(actuel)) combo.setSelectedIndex(i);
    }
    private void copierId(JComboBox<ChoixPersonne> combo, JTextField id) {
        ChoixPersonne choix = (ChoixPersonne) combo.getSelectedItem(); if (choix != null) id.setText(Long.toString(choix.id()));
    }
    private RendezVousDTO selection() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un rendez-vous."); return null; }
        return model.getRendezVousAt(table.convertRowIndexToModel(row));
    }
    private void changerStatut(String statut) {
        RendezVousDTO dto = selection(); if (dto == null) return;
        try { controller.changerStatut(dto.id, statut); refresh(); } catch (Exception e) { erreur(e); }
    }
    private void annulerSelection() {
        RendezVousDTO dto = selection(); if (dto == null) return;
        try { controller.annuler(dto.id); refresh(); } catch (Exception e) { erreur(e); }
    }
    private void erreur(Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Agenda", JOptionPane.ERROR_MESSAGE); }
}

