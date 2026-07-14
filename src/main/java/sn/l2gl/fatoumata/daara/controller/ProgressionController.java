package sn.l2gl.fatoumata.daara.controller;

import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.dao.ProgressionDao;
import sn.l2gl.fatoumata.daara.model.dao.TalibeDao;
import sn.l2gl.fatoumata.daara.model.models.Progression;
import sn.l2gl.fatoumata.daara.model.models.Talibe;
import sn.l2gl.fatoumata.daara.util.CsvExporter;
import sn.l2gl.fatoumata.daara.view.ProgressionView;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProgressionController {

    private final ProgressionDao dao     = new ProgressionDao();
    private final TalibeDao talibeDao    = new TalibeDao();
    private final ProgressionView vue;
    private Progression enCours = null; // null = création, sinon = modification

    public ProgressionController(ProgressionView vue) {
        this.vue = vue;

        vue.getBoutonNouveaux().addActionListener(e -> nouveau());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonChercher().addActionListener(e -> filtrerParTalibe());
        vue.getBoutonToutAfficher().addActionListener(e -> rafraichir());
        vue.getBoutonExporter().addActionListener(e -> exporter());

        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chargerLigneSelectionnee();
        });

        vue.chargerTalibes(talibeDao.listerTous());
        rafraichir();
    }

    private void nouveau() {
        enCours = null;
        vue.reinitialiser();
        vue.chargerTalibes(talibeDao.listerTous());
    }

    private void enregistrer() {
        Talibe talibe      = vue.getTalibeSelectionne();
        String sourate     = vue.getChampSourate().getText().trim();
        String versetsStr  = vue.getChampNombreVersets().getText().trim();
        String dateStr     = vue.getChampDate().getText().trim();
        String appreciation= vue.getChampAppreciation().getText().trim();

        if (talibe == null || sourate.isEmpty() || versetsStr.isEmpty() || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(vue,
                    "Talibé, Sourate, Versets et Date sont obligatoires.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int nombreVersets;
        try {
            nombreVersets = Integer.parseInt(versetsStr);
            if (nombreVersets < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vue,
                    "Le nombre de versets doit être un entier >= 0.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vue,
                    "Format date invalide. Utilisez YYYY-MM-DD.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (enCours == null) {
                Progression p = new Progression(null, talibe, sourate, nombreVersets, date, appreciation);
                dao.inserer(p);
                JOptionPane.showMessageDialog(vue, " Progression enregistrée !");
            } else {
                enCours.setTalibe(talibe);
                enCours.setSourate(sourate);
                enCours.setNombreVersets(nombreVersets);
                enCours.setDateEvaluation(date);
                enCours.setAppreciation(appreciation);
                dao.modifier(enCours);
                JOptionPane.showMessageDialog(vue, " Progression modifiée !");
                enCours = null;
            }
            vue.reinitialiser();
            rafraichir();
        } catch (ProgressionInvalideException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) { JOptionPane.showMessageDialog(vue, "Sélectionnez une progression."); return; }
        String idStr = vue.getValeurCellule(row, 0);
        Long id = Long.parseLong(idStr);

        int confirm = JOptionPane.showConfirmDialog(vue,
                "Supprimer cette progression ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(id);
            JOptionPane.showMessageDialog(vue, " Progression supprimée !");
            vue.reinitialiser();
            rafraichir();
        } catch (ProgressionIntrouvableException | SuppressionImpossibleException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Filtrer par talibé sélectionné dans le ComboBox filtre
    private void filtrerParTalibe() {
        Talibe t = vue.getFiltreParTalibe();
        if (t == null) { rafraichir(); return; }
        vue.afficher(toLignes(dao.listerParTalibe(t.getMatricule())));
    }

    private void chargerLigneSelectionnee() {
        int row = vue.getLigneSelectionnee();
        if (row < 0) return;
        Long id = Long.parseLong(vue.getValeurCellule(row, 0));
        try {
            Progression p = dao.trouverObligatoire(id);
            enCours = p;
            vue.remplir(
                    String.valueOf(p.getId()),
                    p.getTalibe(),
                    p.getSourate(),
                    String.valueOf(p.getNombreVersets()),
                    p.getDateEvaluation().toString(),
                    p.getAppreciation() == null ? "" : p.getAppreciation()
            );
        } catch (ProgressionIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, " " + ex.getMessage());
        }
    }

    public void rafraichir() {
        vue.afficher(toLignes(dao.listerTous()));
    }

    private List<String[]> toLignes(List<Progression> liste) {
        List<String[]> lignes = new ArrayList<>();
        for (Progression p : liste)
            lignes.add(new String[]{
                    String.valueOf(p.getId()),
                    p.getTalibe().getNom() + " " + p.getTalibe().getPrenom(),
                    p.getSourate(),
                    String.valueOf(p.getNombreVersets()),
                    p.getDateEvaluation().toString(),
                    p.getAppreciation() == null ? "" : p.getAppreciation()
            });
        return lignes;
    }

    private void exporter() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("progressions.csv"));
        if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvExporter.exporter(chooser.getSelectedFile(),
                    new String[]{"id", "talibe", "sourate", "nombreVersets", "dateEvaluation", "appreciation"},
                    toLignes(dao.listerTous()));
            JOptionPane.showMessageDialog(vue, " Export CSV réussi !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vue, " Erreur export : " + ex.getMessage());
        }
    }
}