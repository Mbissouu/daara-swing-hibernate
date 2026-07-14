package sn.l2gl.fatoumata.daara.controller;

import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.dao.ClasseDao;
import sn.l2gl.fatoumata.daara.model.dao.MaitreDao;
import sn.l2gl.fatoumata.daara.model.models.Classe;
import sn.l2gl.fatoumata.daara.model.models.Maitre;
import sn.l2gl.fatoumata.daara.model.models.Niveau;
import sn.l2gl.fatoumata.daara.util.CsvExporter;
import sn.l2gl.fatoumata.daara.view.ClasseView;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ClasseController {

    private final ClasseDao dao     = new ClasseDao();
    private final MaitreDao maitreDao = new MaitreDao();
    private final ClasseView vue;
    private Classe enCours = null;

    public ClasseController(ClasseView vue) {
        this.vue = vue;

        vue.getBoutonNouveaux().addActionListener(e -> nouveau());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonToutAfficher().addActionListener(e -> rafraichir());
        vue.getBoutonExporter().addActionListener(e -> exporter());

        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chargerLigneSelectionnee();
        });

        // Charger les maîtres dans le ComboBox
        vue.chargerMaitres(maitreDao.listerTous());
        rafraichir();
    }

    private void nouveau() {
        enCours = null;
        vue.reinitialiser();
        vue.chargerMaitres(maitreDao.listerTous());
    }

    private void enregistrer() {
        String code    = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        String niveau  = (String) vue.getChampNiveau().getSelectedItem();
        Maitre maitre  = vue.getMaitreSelectionne();

        if (code.isEmpty() || libelle.isEmpty() || maitre == null) {
            JOptionPane.showMessageDialog(vue,
                    "Code, Libellé et Maître sont obligatoires.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Classe classe = new Classe(code, libelle, Niveau.valueOf(niveau), maitre);

        try {
            if (enCours == null) {
                dao.inserer(classe);
                JOptionPane.showMessageDialog(vue, "✅ Classe enregistrée !");
            } else {
                dao.modifier(classe);
                JOptionPane.showMessageDialog(vue, "✅ Classe modifiée !");
                enCours = null;
            }
            vue.reinitialiser();
            rafraichir();
        } catch (ClasseDejaExistantException | ClasseIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) { JOptionPane.showMessageDialog(vue, "Sélectionnez une classe."); return; }
        String code = vue.getValeurCellule(row, 0);
        int confirm = JOptionPane.showConfirmDialog(vue,
                "Supprimer la classe " + code + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(code);
            JOptionPane.showMessageDialog(vue, "✅ Classe supprimée !");
            vue.reinitialiser();
            rafraichir();
        } catch (ClasseIntrouvableException | SuppressionImpossibleException ex) {
            JOptionPane.showMessageDialog(vue, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercher() {
        String txt = vue.getChampRecherche().getText().trim();
        if (txt.isEmpty()) { rafraichir(); return; }
        List<Classe> liste = dao.rechercherParLibelle(txt);
        vue.afficher(toLignes(liste));
    }

    private void chargerLigneSelectionnee() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) return;
        String code = vue.getValeurCellule(row, 0);
        try {
            Classe c = dao.trouverObligatoire(code);
            enCours = c;
            vue.remplir(c.getCode(), c.getLibelle(), c.getNiveau().name(), c.getMaitre());
        } catch (ClasseIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, "❌ " + ex.getMessage());
        }
    }

    public void rafraichir() {
        vue.afficher(toLignes(dao.listerTous()));
    }

    private List<String[]> toLignes(List<Classe> liste) {
        List<String[]> lignes = new ArrayList<>();
        for (Classe c : liste)
            lignes.add(new String[]{c.getCode(), c.getLibelle(),
                    c.getNiveau().name(), c.getMaitre().getNom() + " " + c.getMaitre().getPrenom()});
        return lignes;
    }

    private void exporter() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("classes.csv"));
        if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvExporter.exporter(chooser.getSelectedFile(),
                    new String[]{"code", "libelle", "niveau", "maitre"},
                    toLignes(dao.listerTous()));
            JOptionPane.showMessageDialog(vue, "✅ Export CSV réussi !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vue, "❌ Erreur export : " + ex.getMessage());
        }
    }
}