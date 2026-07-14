package sn.l2gl.fatoumata.daara.view;

import lombok.Getter;
import sn.l2gl.fatoumata.daara.model.models.Maitre;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
public class ClasseView extends JPanel {

    private final JTextField champCode        = new JTextField(15);
    private final JTextField champLibelle     = new JTextField(15);
    private final JComboBox<String> champNiveau =
            new JComboBox<>(new String[]{"DEBUTANT", "INTERMEDIAIRE", "AVANCE"});
    private final JComboBox<Maitre> champMaitre = new JComboBox<>();
    private final JTextField champRecherche   = new JTextField(15);

    private final JButton boutonEnregistrer   = new JButton("Enregistrer");
    private final JButton boutonSupprimer     = new JButton("Supprimer");
    private final JButton boutonChercher      = new JButton("Chercher");
    private final JButton boutonToutAfficher  = new JButton("Tout afficher");
    private final JButton boutonExporter      = new JButton("Exporter CSV");
    private final JButton boutonNouveaux      = new JButton("Nouveau");

    private final String[] colonnes = {"Code", "Libellé", "Niveau", "Maître"};
    private final DefaultTableModel tableModel = new DefaultTableModel(colonnes, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public ClasseView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Affiche "Nom Prénom" au lieu de la référence Java par défaut de l'objet
        champMaitre.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Maitre m) {
                    setText(m.getNom() + " " + m.getPrenom());
                }
                return this;
            }
        });

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Informations Classe"));
        form.add(new JLabel("Code :"));      form.add(champCode);
        form.add(new JLabel("Libellé :"));   form.add(champLibelle);
        form.add(new JLabel("Niveau :"));    form.add(champNiveau);
        form.add(new JLabel("Maître :"));    form.add(champMaitre);
        form.add(new JLabel("Recherche :")); form.add(champRecherche);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        boutons.add(boutonNouveaux);
        boutons.add(boutonEnregistrer);
        boutons.add(boutonSupprimer);
        boutons.add(boutonChercher);
        boutons.add(boutonToutAfficher);
        boutons.add(boutonExporter);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Liste des Classes"));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(form, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    /** Charge la liste des maîtres dans le ComboBox */
    public void chargerMaitres(List<Maitre> maitres) {
        champMaitre.removeAllItems();
        for (Maitre m : maitres) champMaitre.addItem(m);
    }

    public Maitre getMaitreSelectionne() {
        return (Maitre) champMaitre.getSelectedItem();
    }

    public void remplir(String code, String libelle, String niveau, Maitre maitre) {
        champCode.setText(code);
        champCode.setEditable(false);
        champLibelle.setText(libelle);
        champNiveau.setSelectedItem(niveau);
        champMaitre.setSelectedItem(maitre);
    }

    public void reinitialiser() {
        champCode.setText("");
        champCode.setEditable(true);
        champLibelle.setText("");
        champNiveau.setSelectedIndex(0);
        champRecherche.setText("");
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