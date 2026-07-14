package sn.l2gl.fatoumata.daara.view;

import lombok.Getter;
import sn.l2gl.fatoumata.daara.model.models.Classe;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
public class TalibeView extends JPanel {

    private final JTextField champMatricule    = new JTextField(15);
    private final JTextField champPrenom       = new JTextField(15);
    private final JTextField champNom          = new JTextField(15);
    private final JTextField champDateNaissance= new JTextField(15); // format YYYY-MM-DD
    private final JTextField champNomTuteur    = new JTextField(15);
    private final JTextField champTelTuteur    = new JTextField(15);
    private final JComboBox<Classe> champClasse= new JComboBox<>();
    private final JTextField champRecherche    = new JTextField(15);

    private final JButton boutonEnregistrer    = new JButton("Enregistrer");
    private final JButton boutonSupprimer      = new JButton("Supprimer");
    private final JButton boutonChercher       = new JButton("Chercher");
    private final JButton boutonToutAfficher   = new JButton("Tout afficher");
    private final JButton boutonExporter       = new JButton("Exporter CSV");
    private final JButton boutonNouveaux       = new JButton("Nouveau");

    private final String[] colonnes = {"Matricule","Prénom","Nom","Date Naissance","Tuteur","Tél Tuteur","Classe"};
    private final DefaultTableModel tableModel = new DefaultTableModel(colonnes, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public TalibeView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Affiche "code - libellé" au lieu de la référence Java par défaut de l'objet
        champClasse.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Classe c) {
                    setText(c.getCode() + " - " + c.getLibelle());
                }
                return this;
            }
        });

        JPanel form = new JPanel(new GridLayout(8, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Informations Talibé"));
        form.add(new JLabel("Matricule :"));       form.add(champMatricule);
        form.add(new JLabel("Prénom :"));          form.add(champPrenom);
        form.add(new JLabel("Nom :"));             form.add(champNom);
        form.add(new JLabel("Date naissance :"));  form.add(champDateNaissance);
        form.add(new JLabel("Nom tuteur :"));      form.add(champNomTuteur);
        form.add(new JLabel("Tél tuteur :"));      form.add(champTelTuteur);
        form.add(new JLabel("Classe :"));          form.add(champClasse);
        form.add(new JLabel("Recherche :"));       form.add(champRecherche);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        boutons.add(boutonNouveaux);
        boutons.add(boutonEnregistrer);
        boutons.add(boutonSupprimer);
        boutons.add(boutonChercher);
        boutons.add(boutonToutAfficher);
        boutons.add(boutonExporter);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Liste des Talibés"));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(form, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void chargerClasses(List<Classe> classes) {
        champClasse.removeAllItems();
        for (Classe c : classes) champClasse.addItem(c);
    }

    public Classe getClasseSelectionnee() {
        return (Classe) champClasse.getSelectedItem();
    }

    public void remplir(String matricule, String prenom, String nom,
                        String dateNaissance, String nomTuteur,
                        String telTuteur, Classe classe) {
        champMatricule.setText(matricule);
        champMatricule.setEditable(false);
        champPrenom.setText(prenom);
        champNom.setText(nom);
        champDateNaissance.setText(dateNaissance);
        champNomTuteur.setText(nomTuteur);
        champTelTuteur.setText(telTuteur);
        champClasse.setSelectedItem(classe);
    }

    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champPrenom.setText("");
        champNom.setText("");
        champDateNaissance.setText("");
        champNomTuteur.setText("");
        champTelTuteur.setText("");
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