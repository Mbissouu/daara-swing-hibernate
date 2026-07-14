package sn.l2gl.fatoumata.daara.view;

import lombok.Getter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

@Getter
public class MaitreView extends JPanel {

    private final JTextField champMatricule   = new JTextField(15);
    private final JTextField champNom         = new JTextField(15);
    private final JTextField champPrenom      = new JTextField(15);
    private final JTextField champTelephone   = new JTextField(15);
    private final JTextField champRecherche   = new JTextField(15);

    private final JButton boutonEnregistrer   = new JButton("Enregistrer");
    private final JButton boutonSupprimer     = new JButton("Supprimer");
    private final JButton boutonChercher      = new JButton("Chercher");
    private final JButton boutonToutAfficher  = new JButton("Tout afficher");
    private final JButton boutonExporter      = new JButton("Exporter CSV");
    private final JButton boutonNouveaux      = new JButton("Nouveau");

    private final String[] colonnes = {"Matricule", "Nom", "Prénom", "Téléphone"};
    private final DefaultTableModel tableModel = new DefaultTableModel(colonnes, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public MaitreView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- Formulaire ----
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Informations Maître"));
        form.add(new JLabel("Matricule :")); form.add(champMatricule);
        form.add(new JLabel("Nom :"));      form.add(champNom);
        form.add(new JLabel("Prénom :"));   form.add(champPrenom);
        form.add(new JLabel("Téléphone :")); form.add(champTelephone);
        form.add(new JLabel("Recherche :")); form.add(champRecherche);

        // ---- Boutons ----
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        boutons.add(boutonNouveaux);
        boutons.add(boutonEnregistrer);
        boutons.add(boutonSupprimer);
        boutons.add(boutonChercher);
        boutons.add(boutonToutAfficher);
        boutons.add(boutonExporter);

        // ---- Table ----
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Liste des Maîtres"));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(form, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    /** Remplit les champs avec les données d'un maître sélectionné */
    public void remplir(String matricule, String nom, String prenom, String telephone) {
        champMatricule.setText(matricule);
        champMatricule.setEditable(false); // clé non modifiable
        champNom.setText(nom);
        champPrenom.setText(prenom);
        champTelephone.setText(telephone);
    }

    /** Vide tous les champs */
    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champNom.setText("");
        champPrenom.setText("");
        champTelephone.setText("");
        champRecherche.setText("");
        tableModel.setRowCount(0);
    }

    /** Affiche la liste dans la table */
    public void afficher(java.util.List<String[]> lignes) {
        tableModel.setRowCount(0);
        for (String[] l : lignes) tableModel.addRow(l);
    }

    /** Retourne la ligne sélectionnée dans la table */
    public int getLigneSelectionnee() {
        return table.getSelectedRow();
    }

    /** Retourne la valeur d'une cellule */
    public String getValeurCellule(int row, int col) {
        return (String) tableModel.getValueAt(row, col);
    }
}