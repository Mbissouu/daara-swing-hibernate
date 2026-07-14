package sn.l2gl.fatoumata.daara.controller;

import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.dao.MaitreDao;
import sn.l2gl.fatoumata.daara.model.models.Maitre;
import sn.l2gl.fatoumata.daara.util.CsvExporter;
import sn.l2gl.fatoumata.daara.view.MaitreView;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MaitreController {

    private final MaitreDao dao = new MaitreDao();
    private final MaitreView vue;
    private Maitre enCours = null; // null = création, sinon = modification

    public MaitreController(MaitreView vue) {
        this.vue = vue;

        // Brancher les boutons
        vue.getBoutonNouveaux().addActionListener(e -> nouveau());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonToutAfficher().addActionListener(e -> rafraichir());
        vue.getBoutonExporter().addActionListener(e -> exporter());

        // Clic sur une ligne → charger dans le formulaire
        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chargerLigneSelectionnee();
        });

        rafraichir();
    }

    private void nouveau() {
        enCours = null;
        vue.reinitialiser();
    }

    private void enregistrer() {
        String matricule = vue.getChampMatricule().getText().trim();
        String nom       = vue.getChampNom().getText().trim();
        String prenom    = vue.getChampPrenom().getText().trim();
        String telephone = vue.getChampTelephone().getText().trim();

        if (matricule.isEmpty() || nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(vue,
                    "Matricule, Nom et Prénom sont obligatoires.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Maitre maitre = new Maitre(matricule, nom, prenom, telephone);

        try {
            if (enCours == null) {
                dao.inserer(maitre);
                JOptionPane.showMessageDialog(vue, " Maître enregistré !");
            } else {
                dao.modifier(maitre);
                JOptionPane.showMessageDialog(vue, " Maître modifié !");
                enCours = null;
            }
            vue.reinitialiser();
            rafraichir();
        } catch (MaitreDejaExistantException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (MaitreIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez un maître dans la table.");
            return;
        }
        String matricule = vue.getValeurCellule(row, 0);
        int confirm = JOptionPane.showConfirmDialog(vue,
                "Supprimer le maître " + matricule + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(matricule);
            JOptionPane.showMessageDialog(vue, " Maître supprimé !");
            vue.reinitialiser();
            rafraichir();
        } catch (MaitreIntrouvableException | SuppressionImpossibleException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercher() {
        String txt = vue.getChampRecherche().getText().trim();
        if (txt.isEmpty()) { rafraichir(); return; }

        List<Maitre> liste = dao.rechercherParNom(txt);
        List<String[]> lignes = new ArrayList<>();
        for (Maitre m : liste)
            lignes.add(new String[]{m.getMatricule(), m.getNom(), m.getPrenom(), m.getTelephone()});
        vue.afficher(lignes);
    }

    private void chargerLigneSelectionnee() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) return;
        String matricule = vue.getValeurCellule(row, 0);
        try {
            Maitre m = dao.trouverObligatoire(matricule);
            enCours = m;
            vue.remplir(m.getMatricule(), m.getNom(), m.getPrenom(), m.getTelephone());
        } catch (MaitreIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage());
        }
    }

    public void rafraichir() {
        List<Maitre> liste = dao.listerTous();
        List<String[]> lignes = new ArrayList<>();
        for (Maitre m : liste)
            lignes.add(new String[]{m.getMatricule(), m.getNom(), m.getPrenom(),
                    m.getTelephone() == null ? "" : m.getTelephone()});
        vue.afficher(lignes);
    }

    private void exporter() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("maitres.csv"));
        if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;

        List<Maitre> liste = dao.listerTous();
        List<String[]> lignes = new ArrayList<>();
        for (Maitre m : liste)
            lignes.add(new String[]{m.getMatricule(), m.getNom(), m.getPrenom(),
                    m.getTelephone() == null ? "" : m.getTelephone()});
        try {
            CsvExporter.exporter(chooser.getSelectedFile(),
                    new String[]{"matricule", "nom", "prenom", "telephone"}, lignes);
            JOptionPane.showMessageDialog(vue, " Export CSV réussi !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vue, " Erreur export : " + ex.getMessage());
        }
    }
}