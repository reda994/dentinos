package ma.dentinos.ui.model;

import ma.dentinos.dto.PatientDTO;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Modèle Swing qui expose les informations utiles à la liste des patients. */
public class PatientTableModel extends AbstractTableModel {

    private static final String[] COLUMN_NAMES = {
            "ID", "Nom", "Prénom", "Téléphone", "CIN"
    };

    private final List<PatientDTO> patients = new ArrayList<>();

    @Override
    public int getRowCount() {
        return patients.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 0 ? Long.class : String.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        PatientDTO patient = patients.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> patient.getIdPatient();
            case 1 -> patient.getNom();
            case 2 -> patient.getPrenom();
            case 3 -> patient.getTelephone();
            case 4 -> patient.getCin();
            default -> throw new IndexOutOfBoundsException("Colonne inconnue : " + columnIndex);
        };
    }

    /** Remplace le contenu du tableau après une recherche ou un chargement. */
    public void setPatients(List<PatientDTO> nouveauxPatients) {
        patients.clear();
        if (nouveauxPatients != null) {
            nouveauxPatients.stream()
                    .filter(Objects::nonNull)
                    .forEach(patients::add);
        }
        fireTableDataChanged();
    }

    /** Ajoute une ligne au tableau. */
    public void ajouterPatient(PatientDTO patient) {
        Objects.requireNonNull(patient, "Le patient est obligatoire.");
        int nouvelleLigne = patients.size();
        patients.add(patient);
        fireTableRowsInserted(nouvelleLigne, nouvelleLigne);
    }

    /** Remplace le patient de la ligne indiquée. */
    public void modifierPatient(int rowIndex, PatientDTO patient) {
        Objects.requireNonNull(patient, "Le patient est obligatoire.");
        patients.set(rowIndex, patient);
        fireTableRowsUpdated(rowIndex, rowIndex);
    }

    /** Supprime une ligne du modèle visuel (sans supprimer le patient en base). */
    public void retirerPatient(int rowIndex) {
        patients.remove(rowIndex);
        fireTableRowsDeleted(rowIndex, rowIndex);
    }

    /** Retourne le DTO associé à la ligne pour les actions du contrôleur. */
    public PatientDTO getPatientAt(int rowIndex) {
        return patients.get(rowIndex);
    }
}
