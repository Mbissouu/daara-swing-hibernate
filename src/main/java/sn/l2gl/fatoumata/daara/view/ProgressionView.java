package sn.l2gl.fatoumata.daara.view;

import lombok.Getter;
import sn.l2gl.fatoumata.daara.model.models.Talibe;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
public class ProgressionView extends JPanel {

    private final JComboBox<Talibe> champTalibe   = new JComboBox<>();
    private final JTextField champSourate         = new JTextField(15);
    private final JTextField champNombreVersets   = new JTextField(15);
    private final JTextField champDate            = new JTextField(15); // YYYY-MM-DD
    private final JTextField champAppreciation    = new JTextField(15);
    private final JComboBox<Talibe> champFiltreParTalibe = new JComboBox<>();

    private final JButton boutonEnregistrer       = new JButton("Enregistrer");
    private final JButton boutonSupprimer         = new JButton("Supprimer");
    private final JButton boutonChercher          = new JButton("Chercher");
    private final JButton boutonToutAfficher      = new JButton("Tout afficher");
    private final JButton boutonExporter          = new JButton("Exporter CSV");
    private final JButton boutonNouveaux          = new JButton("Nouveau");

    private final String[] colonnes = {"ID","Talibé","Sourate","Versets","Date","Appréciation"};
    private final DefaultTableModel tableModel = new DefaultTableModel(colonnes, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public ProgressionView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Affiche "Nom Prénom" au lieu de la référence Java par défaut de l'objet
        DefaultListCellRenderer rendererTalibe = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Talibe t) {
                    setText(t.getNom() + " " + t.getPrenom());
                } else {
                    setText("-- Tous --");
                }
                return this;
            }
        };
        champTalibe.setRenderer(rendererTalibe);
        champFiltreParTalibe.setRenderer(rendererTalibe);

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Informations Progression"));
        form.add(new JLabel("Talibé :"));          form.add(champTalibe);
        form.add(new JLabel("Sourate :"));         form.add(champSourate);
        form.add(new JLabel("Nb versets :"));      form.add(champNombreVersets);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(champDate);
        form.add(new JLabel("Appréciation :"));    form.add(champAppreciation);
        form.add(new JLabel("Filtrer par talibé:")); form.add(champFiltreParTalibe);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        boutons.add(boutonNouveaux);
        boutons.add(boutonEnregistrer);
        boutons.add(boutonSupprimer);
        boutons.add(boutonChercher);
        boutons.add(boutonToutAfficher);
        boutons.add(boutonExporter);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Liste des Progressions"));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(form, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void chargerTalibes(List<Talibe> talibes) {
        champTalibe.removeAllItems();
        champFiltreParTalibe.removeAllItems();
        champFiltreParTalibe.addItem(null); // option "tous"
        for (Talibe t : talibes) {
            champTalibe.addItem(t);
            champFiltreParTalibe.addItem(t);
        }
    }

    public Talibe getTalibeSelectionne() {
        return (Talibe) champTalibe.getSelectedItem();
    }

    public Talibe getFiltreParTalibe() {
        return (Talibe) champFiltreParTalibe.getSelectedItem();
    }

    public void remplir(String id, Talibe talibe, String sourate,
                        String nombreVersets, String date, String appreciation) {
        champTalibe.setSelectedItem(talibe);
        champSourate.setText(sourate);
        champNombreVersets.setText(nombreVersets);
        champDate.setText(date);
        champAppreciation.setText(appreciation);
    }

    public void reinitialiser() {
        champSourate.setText("");
        champNombreVersets.setText("");
        champDate.setText("");
        champAppreciation.setText("");
        tableModel.setRowCount(0);
    }

    public void afficher(List<String[]> lignes) {
        tableModel.setRowCount(0);
        for (String[] l : lignes) tableModel.addRow(l);
    }

    public int getLigneSelectionnee() { return table.getSelectedRow(); }
    public String getValeurCellule(int row, int col) {
        return (String) tableModel.getValueAt(row, col);
    }
}