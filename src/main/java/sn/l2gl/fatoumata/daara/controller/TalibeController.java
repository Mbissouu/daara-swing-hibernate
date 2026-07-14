package sn.l2gl.fatoumata.daara.controller;

import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.dao.ClasseDao;
import sn.l2gl.fatoumata.daara.model.dao.TalibeDao;
import sn.l2gl.fatoumata.daara.model.models.Classe;
import sn.l2gl.fatoumata.daara.model.models.Talibe;
import sn.l2gl.fatoumata.daara.util.CsvExporter;
import sn.l2gl.fatoumata.daara.view.TalibeView;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TalibeController {

    private final TalibeDao dao      = new TalibeDao();
    private final ClasseDao classeDao = new ClasseDao();
    private final TalibeView vue;
    private Talibe enCours = null;

    public TalibeController(TalibeView vue) {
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

        vue.chargerClasses(classeDao.listerTous());
        rafraichir();
    }

    private void nouveau() {
        enCours = null;
        vue.reinitialiser();
        vue.chargerClasses(classeDao.listerTous());
    }

    private void enregistrer() {
        String matricule    = vue.getChampMatricule().getText().trim();
        String prenom       = vue.getChampPrenom().getText().trim();
        String nom          = vue.getChampNom().getText().trim();
        String dateStr      = vue.getChampDateNaissance().getText().trim();
        String nomTuteur    = vue.getChampNomTuteur().getText().trim();
        String telTuteur    = vue.getChampTelTuteur().getText().trim();
        Classe classe       = vue.getClasseSelectionnee();

        if (matricule.isEmpty() || prenom.isEmpty() || nom.isEmpty()
                || dateStr.isEmpty() || nomTuteur.isEmpty() || classe == null) {
            JOptionPane.showMessageDialog(vue,
                    "Tous les champs obligatoires doivent être remplis.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate dateNaissance;
        try {
            dateNaissance = LocalDate.parse(dateStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vue,
                    "Format date invalide. Utilisez YYYY-MM-DD.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Talibe talibe = new Talibe(matricule, prenom, nom, dateNaissance, nomTuteur, telTuteur, classe);

        try {
            if (enCours == null) {
                dao.inserer(talibe);
                JOptionPane.showMessageDialog(vue, " Talibé enregistré !");
            } else {
                dao.modifier(talibe);
                JOptionPane.showMessageDialog(vue, " Talibé modifié !");
                enCours = null;
            }
            vue.reinitialiser();
            rafraichir();
        } catch (TalibeDejaExistantException | TalibeIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) { JOptionPane.showMessageDialog(vue, "Sélectionnez un talibé."); return; }
        String matricule = vue.getValeurCellule(row, 0);
        int confirm = JOptionPane.showConfirmDialog(vue,
                "Supprimer le talibé " + matricule + " ? (ses progressions seront aussi supprimées)",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(matricule);
            JOptionPane.showMessageDialog(vue, " Talibé supprimé !");
            vue.reinitialiser();
            rafraichir();
        } catch (TalibeIntrouvableException | SuppressionImpossibleException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercher() {
        String txt = vue.getChampRecherche().getText().trim();
        if (txt.isEmpty()) { rafraichir(); return; }
        vue.afficher(toLignes(dao.rechercherParNom(txt)));
    }

    private void chargerLigneSelectionnee() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) return;
        String matricule = vue.getValeurCellule(row, 0);
        try {
            Talibe t = dao.trouverObligatoire(matricule);
            enCours = t;
            vue.remplir(t.getMatricule(), t.getPrenom(), t.getNom(),
                    t.getDateNaissance().toString(),
                    t.getNomTuteur(),
                    t.getTelephoneTuteur() == null ? "" : t.getTelephoneTuteur(),
                    t.getClasse());
        } catch (TalibeIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage());
        }
    }

    public void rafraichir() {
        vue.afficher(toLignes(dao.listerTous()));
    }

    private List<String[]> toLignes(List<Talibe> liste) {
        List<String[]> lignes = new ArrayList<>();
        for (Talibe t : liste)
            lignes.add(new String[]{
                    t.getMatricule(), t.getPrenom(), t.getNom(),
                    t.getDateNaissance().toString(),
                    t.getNomTuteur(),
                    t.getTelephoneTuteur() == null ? "" : t.getTelephoneTuteur(),
                    t.getClasse().getCode()
            });
        return lignes;
    }

    private void exporter() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("talibes.csv"));
        if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvExporter.exporter(chooser.getSelectedFile(),
                    new String[]{"matricule", "prenom", "nom", "dateNaissance", "classe"},
                    toLignes(dao.listerTous()));
            JOptionPane.showMessageDialog(vue, " Export CSV réussi !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vue, " Erreur export : " + ex.getMessage());
        }
    }
}