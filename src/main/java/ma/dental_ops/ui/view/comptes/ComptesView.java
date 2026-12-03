package ma.dental_ops.ui.view.comptes;

import ma.dental_ops.dto.utilisateur.UtilisateurDto;
import ma.dental_ops.ui.controller.GestionComptesController;
import ma.dental_ops.ui.model.UtilisateurTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * E-12 (gestion par le médecin) : liste des comptes, création, modification,
 * activation / désactivation, réinitialisation du mot de passe et paramètres du cabinet.
 */
public class ComptesView extends JFrame {

    private final GestionComptesController controller;
    private final UtilisateurTableModel modele = new UtilisateurTableModel();
    private final JTable table = new JTable(modele);
    private final JButton modifier = new JButton("Modifier");
    private final JButton etat = new JButton("Désactiver");
    private final JButton motDePasse = new JButton("Réinitialiser le mot de passe");
    private final JLabel resume = new JLabel(" ");

    public ComptesView(GestionComptesController controller) {
        super("DentalSoft - Comptes et paramètres du cabinet");
        this.controller = controller;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel titre = new JLabel("Comptes utilisateurs");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        entete.add(titre, BorderLayout.WEST);
        entete.add(resume, BorderLayout.EAST);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.getSelectionModel().addListSelectionListener(e -> majBoutons());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    modifierCompte();
                }
            }
        });

        JButton nouveau = new JButton("Nouveau compte");
        JButton cabinet = new JButton("Paramètres du cabinet");
        nouveau.addActionListener(e -> nouveauCompte());
        modifier.addActionListener(e -> modifierCompte());
        etat.addActionListener(e -> changerEtat());
        motDePasse.addActionListener(e -> reinitialiserMotDePasse());
        cabinet.addActionListener(e -> new CabinetParametresDialog(this, controller).setVisible(true));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        actions.add(nouveau);
        actions.add(modifier);
        actions.add(etat);
        actions.add(motDePasse);
        actions.add(cabinet);

        JPanel centre = new JPanel(new BorderLayout());
        centre.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        centre.add(new JScrollPane(table), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(entete, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        setSize(900, 520);
        setLocationRelativeTo(null);

        charger();
    }

    private void charger() {
        try {
            modele.setComptes(controller.listerComptes());
            long actifs = 0;
            for (int i = 0; i < modele.getRowCount(); i++) {
                if (modele.getCompte(i).actif()) {
                    actifs++;
                }
            }
            resume.setText(modele.getRowCount() + " compte(s), dont " + actifs + " actif(s)");
        } catch (RuntimeException erreur) {
            ChampsFormulaire.message(this, erreur);
        }
        majBoutons();
    }

    private UtilisateurDto selection() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : modele.getCompte(table.convertRowIndexToModel(ligne));
    }

    private void majBoutons() {
        UtilisateurDto compte = selection();
        modifier.setEnabled(compte != null);
        motDePasse.setEnabled(compte != null);
        etat.setEnabled(compte != null);
        etat.setText(compte != null && !compte.actif() ? "Activer" : "Désactiver");
    }

    private void nouveauCompte() {
        if (new CompteFormDialog(this, controller, null).afficher()) {
            charger();
        }
    }

    private void modifierCompte() {
        UtilisateurDto compte = selection();
        if (compte != null && new CompteFormDialog(this, controller, compte).afficher()) {
            charger();
        }
    }

    private void changerEtat() {
        UtilisateurDto compte = selection();
        if (compte == null) {
            return;
        }
        String action = compte.actif() ? "désactiver" : "activer";
        int choix = JOptionPane.showConfirmDialog(this,
                "Voulez-vous " + action + " le compte de " + compte.nomComplet() + " (" + compte.login() + ") ?"
                        + (compte.actif() ? "\nCette personne ne pourra plus se connecter." : ""),
                "Confirmer", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.changerEtat(compte);
            charger();
        } catch (RuntimeException erreur) {
            ChampsFormulaire.message(this, erreur);
        }
    }

    private void reinitialiserMotDePasse() {
        UtilisateurDto compte = selection();
        if (compte != null && new MotDePasseDialog(this, controller, compte).afficher()) {
            JOptionPane.showMessageDialog(this,
                    "Le mot de passe de " + compte.login() + " a été modifié.",
                    "Mot de passe", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
