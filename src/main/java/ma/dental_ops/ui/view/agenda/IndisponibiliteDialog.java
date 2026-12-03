package ma.dental_ops.ui.view.agenda;

import ma.dental_ops.dto.agenda.DeclarationIndisponibilite;
import ma.dental_ops.dto.agenda.IndisponibiliteRequest;
import ma.dental_ops.service.api.IndisponibiliteValidator;
import ma.dental_ops.service.shared.exception.ValidationException;
import ma.dental_ops.ui.controller.AgendaController;
import ma.dental_ops.ui.view.charte.BoutonCharte;
import ma.dental_ops.ui.view.charte.Charte;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

/** Saisie d'une indisponibilité, avec une erreur sous chaque champ. */
class IndisponibiliteDialog extends JDialog {

    private final AgendaController controller;
    private final JSpinner debut = spinner(LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).plusHours(1));
    private final JSpinner fin = spinner(LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).plusHours(2));
    private final JTextField motif = Charte.champ(new JTextField(28));
    private final JLabel erreurDebut = erreur();
    private final JLabel erreurFin = erreur();
    private final JLabel erreurMotif = erreur();
    private final JLabel erreurGenerale = erreur();
    private DeclarationIndisponibilite resultat;

    IndisponibiliteDialog(Window parent, AgendaController controller) {
        super(parent, "Déclarer une indisponibilité", ModalityType.APPLICATION_MODAL);
        this.controller = controller;

        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setOpaque(false);
        formulaire.setBorder(BorderFactory.createEmptyBorder(4, 28, 4, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        bloc(formulaire, c, 0, 0, "Début", debut, erreurDebut);
        bloc(formulaire, c, 1, 0, "Fin", fin, erreurFin);
        c.gridwidth = 2;
        bloc(formulaire, c, 0, 3, "Motif (facultatif)", motif, erreurMotif);
        c.gridx = 0;
        c.gridy = 6;
        formulaire.add(erreurGenerale, c);

        JLabel titre = new JLabel("Déclarer une indisponibilité");
        titre.setFont(Charte.police(Font.BOLD, 20));
        titre.setForeground(Charte.PETROLE);
        JLabel aide = new JLabel("<html>Aucun rendez-vous ne pourra être pris sur cette période.<br>"
                + "Les rendez-vous déjà pris seront listés pour être déplacés.</html>");
        aide.setFont(Charte.SOUS_TITRE);
        aide.setForeground(Charte.TEXTE_SECONDAIRE);
        JPanel entete = new JPanel(new BorderLayout(0, 6));
        entete.setOpaque(false);
        entete.setBorder(BorderFactory.createEmptyBorder(24, 28, 12, 28));
        entete.add(titre, BorderLayout.NORTH);
        entete.add(aide, BorderLayout.CENTER);

        BoutonCharte enregistrer = Charte.boutonPrincipal("Enregistrer", null);
        BoutonCharte annuler = Charte.boutonSecondaire("Annuler", null);
        enregistrer.addActionListener(e -> enregistrer());
        annuler.addActionListener(e -> dispose());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Charte.GRIS_CLAIR),
                BorderFactory.createEmptyBorder(16, 28, 20, 18)));
        boutons.add(annuler);
        boutons.add(enregistrer);

        JPanel fond = new JPanel(new BorderLayout());
        fond.setBackground(Charte.BLANC);
        fond.add(entete, BorderLayout.NORTH);
        fond.add(formulaire, BorderLayout.CENTER);
        fond.add(boutons, BorderLayout.SOUTH);
        setContentPane(fond);
        getRootPane().setDefaultButton(enregistrer);
        pack();
        setLocationRelativeTo(parent);
    }

    /** Ouvre la fenêtre ; renvoie le résultat, ou null si l'utilisateur annule. */
    DeclarationIndisponibilite afficher() {
        setVisible(true);
        return resultat;
    }

    private void enregistrer() {
        for (JLabel l : new JLabel[]{erreurDebut, erreurFin, erreurMotif, erreurGenerale}) {
            l.setText(" ");
        }
        try {
            resultat = controller.declarerIndisponibilite(new IndisponibiliteRequest(
                    valeur(debut), valeur(fin), motif.getText()));
            dispose();
        } catch (ValidationException e) {
            Map<String, String> erreurs = e.getErreurs();
            erreurDebut.setText(erreurs.getOrDefault(IndisponibiliteValidator.CHAMP_DEBUT, " "));
            erreurFin.setText(erreurs.getOrDefault(IndisponibiliteValidator.CHAMP_FIN, " "));
            erreurMotif.setText(erreurs.getOrDefault(IndisponibiliteValidator.CHAMP_MOTIF, " "));
            pack();
        } catch (RuntimeException e) {
            erreurGenerale.setText(e.getMessage());
            pack();
        }
    }

    private static void bloc(JPanel panel, GridBagConstraints c, int x, int y, String libelle, JComponent champ, JLabel erreur) {
        c.gridx = x;
        c.gridy = y;
        c.insets = new Insets(0, 0, 0, x == 0 && c.gridwidth == 1 ? 16 : 0);
        panel.add(Charte.libelle(libelle), c);
        c.gridy = y + 1;
        c.insets = new Insets(6, 0, 0, x == 0 && c.gridwidth == 1 ? 16 : 0);
        panel.add(champ, c);
        c.gridy = y + 2;
        c.insets = new Insets(3, 0, 10, 0);
        panel.add(erreur, c);
    }

    private static JSpinner spinner(LocalDateTime valeur) {
        JSpinner s = new JSpinner(new SpinnerDateModel(
                Date.from(valeur.atZone(ZoneId.systemDefault()).toInstant()), null, null, java.util.Calendar.MINUTE));
        s.setEditor(new JSpinner.DateEditor(s, "dd/MM/yyyy HH:mm"));
        s.setFont(Charte.TEXTE_NORMAL);
        s.setBorder(Charte.bordureChamp());
        ((JSpinner.DefaultEditor) s.getEditor()).getTextField().setBorder(BorderFactory.createEmptyBorder());
        return s;
    }

    private static LocalDateTime valeur(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                .truncatedTo(ChronoUnit.MINUTES);
    }

    private static JLabel erreur() {
        return Charte.erreur();
    }
}
