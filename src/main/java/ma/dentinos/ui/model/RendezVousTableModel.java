package ma.dentinos.ui.model;
import ma.dentinos.dto.RendezVousDTO; import javax.swing.table.AbstractTableModel; import java.util.*;
public class RendezVousTableModel extends AbstractTableModel {
 private final String[] columns={"ID","Patient","Médecin","Date","Début","Fin","Motif","Statut"}; private List<RendezVousDTO> rows=new ArrayList<>();
 public void setRendezVous(List<RendezVousDTO> value){rows=new ArrayList<>(value);fireTableDataChanged();} public RendezVousDTO getRendezVousAt(int row){return rows.get(row);} public int getRowCount(){return rows.size();} public int getColumnCount(){return columns.length;} public String getColumnName(int c){return columns[c];}
 public Object getValueAt(int r,int c){RendezVousDTO d=rows.get(r);return switch(c){case 0->d.id;case 1->d.patientNom==null?"Patient #"+d.patientId:d.patientNom;case 2->d.medecinNom==null?"Médecin #"+d.medecinId:d.medecinNom;case 3->d.dateRdv;case 4->d.heureDebut;case 5->d.heureFin;case 6->d.motif;case 7->d.statut;default->"";};}
}
