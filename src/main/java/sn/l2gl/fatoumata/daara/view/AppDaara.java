package sn.l2gl.fatoumata.daara.view;

import sn.l2gl.fatoumata.daara.controller.*;

import javax.swing.*;
import java.awt.*;

public class AppDaara extends JFrame {

    public AppDaara() {
        setTitle("Gestion Daara");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Créer les vues
        MaitreView maitreView         = new MaitreView();
        ClasseView classeView         = new ClasseView();
        TalibeView talibeView         = new TalibeView();
        ProgressionView progressionView = new ProgressionView();

        // Créer les contrôleurs (ils branchent les boutons automatiquement)
        new MaitreController(maitreView);
        new ClasseController(classeView);
        new TalibeController(talibeView);
        new ProgressionController(progressionView);

        // Onglets
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab(" Maîtres",      maitreView);
        onglets.addTab(" Classes",       classeView);
        onglets.addTab(" Talibés",       talibeView);
        onglets.addTab(" Progressions",  progressionView);

        add(onglets, BorderLayout.CENTER);
        setVisible(true);
    }

    public static void main(String[] args) {
        // Lancer l'interface dans le thread Swing
        SwingUtilities.invokeLater(AppDaara::new);
    }
}