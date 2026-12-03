
package ma.dental_ops.ui.view;

import ma.dental_ops.domain.*;
import ma.dental_ops.ui.controller.OrdonnanceController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdonnanceView extends JFrame {

    private final OrdonnanceController controller;

    private JTextField txtConsultation;
    private JTextField txtDate;
    private JTextArea txtInstructions;

    private JComboBox<Medicament> cmbMedicament;
    private JTextField txtPosologie;
    private JTextField txtDuree;
    private JTextField txtQuantite;

    private DefaultTableModel lignesModel;
    private DefaultTableModel ordonnancesModel;

    private final List<OrdonnanceMedicament> lignes = new ArrayList<>();

    public OrdonnanceView(OrdonnanceController controller) {
        this.controller = controller;

        setTitle("Gestion des ordonnances");
        setMinimumSize(new Dimension(900, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        chargerMedicaments();
        chargerOrdonnances();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 248, 250));

        JLabel titre = new JLabel("Gestion des ordonnances");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        titre.setForeground(new Color(20, 60, 90));
        titre.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        add(titre, BorderLayout.NORTH);

        JPanel contenu = new JPanel(new GridLayout(2, 1, 10, 10));
        contenu.setBackground(new Color(245, 248, 250));
        contenu.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        contenu.add(creerFormulaire());
        contenu.add(creerListeOrdonnances());

        add(contenu, BorderLayout.CENTER);
    }

    private JPanel creerFormulaire() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Nouvelle ordonnance"));

        JPanel formulaire = new JPanel(new GridLayout(0, 4, 12, 12));
        formulaire.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        formulaire.setBackground(Color.WHITE);

        txtConsultation = new JTextField();
        txtDate = new JTextField(LocalDate.now().toString());
        txtInstructions = new JTextArea(2, 20);
        txtInstructions.setLineWrap(true);

        cmbMedicament = new JComboBox<>();

        txtPosologie = new JTextField();
        txtDuree = new JTextField();
        txtQuantite = new JTextField();

        formulaire.add(new JLabel("ID Consultation :"));
        formulaire.add(txtConsultation);
        formulaire.add(new JLabel("Date :"));
        formulaire.add(txtDate);

        formulaire.add(new JLabel("Instructions :"));
        formulaire.add(new JScrollPane(txtInstructions));
        formulaire.add(new JLabel("Médicament :"));
        formulaire.add(cmbMedicament);

        formulaire.add(new JLabel("Posologie :"));
        formulaire.add(txtPosologie);
        formulaire.add(new JLabel("Durée :"));
        formulaire.add(txtDuree);

        JPanel bas = new JPanel(new BorderLayout(5, 5));
        bas.setBackground(Color.WHITE);

        JPanel quantitePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        quantitePanel.setBackground(Color.WHITE);
        quantitePanel.add(new JLabel("Quantité :"));
        quantitePanel.add(txtQuantite);

        JButton btnAjouterLigne = new JButton("Ajouter médicament");
        btnAjouterLigne.setBackground(new Color(25, 135, 84));
        btnAjouterLigne.setForeground(Color.WHITE);

        btnAjouterLigne.addActionListener(e -> ajouterLigne());

        quantitePanel.add(btnAjouterLigne);
        bas.add(quantitePanel, BorderLayout.NORTH);

        lignesModel = new DefaultTableModel(
                new String[]{"Médicament", "Posologie", "Durée", "Quantité"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tableLignes = new JTable(lignesModel);
        bas.add(new JScrollPane(tableLignes), BorderLayout.CENTER);

        JButton btnEnregistrer = new JButton("Enregistrer ordonnance");
        btnEnregistrer.setBackground(new Color(20, 60, 90));
        btnEnregistrer.setForeground(Color.WHITE);
        btnEnregistrer.addActionListener(e -> enregistrerOrdonnance());

        JButton btnVider = new JButton("Vider");
        btnVider.addActionListener(e -> viderFormulaire());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(Color.WHITE);
        actions.add(btnVider);
        actions.add(btnEnregistrer);

        bas.add(actions, BorderLayout.SOUTH);

        panel.add(formulaire, BorderLayout.NORTH);
        panel.add(bas, BorderLayout.CENTER);

        return panel;
    }

    private JPanel creerListeOrdonnances() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Liste des ordonnances"));

        ordonnancesModel = new DefaultTableModel(
                new String[]{"ID", "Consultation", "Date", "Instructions"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(ordonnancesModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnSupprimer = new JButton("Supprimer ordonnance");
        btnSupprimer.setBackground(new Color(220, 53, 69));
        btnSupprimer.setForeground(Color.WHITE);

        btnSupprimer.addActionListener(e -> supprimerOrdonnance(table));

        JButton btnActualiser = new JButton("Actualiser");
        btnActualiser.addActionListener(e -> chargerOrdonnances());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(Color.WHITE);
        actions.add(btnActualiser);
        actions.add(btnSupprimer);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void chargerMedicaments() {
        try {
            cmbMedicament.removeAllItems();

            for (Medicament medicament : controller.afficherMedicamentsDisponibles()) {
                cmbMedicament.addItem(medicament);
            }

            cmbMedicament.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {

                    super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);

                    if (value instanceof Medicament) {
                        setText(((Medicament) value).getNom());
                    }
                    return this;
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de chargement des médicaments : " + e.getMessage());
        }
    }

    private void ajouterLigne() {
        try {
            Medicament medicament =
                    (Medicament) cmbMedicament.getSelectedItem();

            if (medicament == null) {
                throw new IllegalArgumentException("Sélectionnez un médicament");
            }

            String posologie = txtPosologie.getText().trim();
            String duree = txtDuree.getText().trim();
            int quantite = Integer.parseInt(txtQuantite.getText().trim());

            if (posologie.isEmpty() || quantite <= 0) {
                throw new IllegalArgumentException(
                        "Veuillez saisir une posologie et une quantité valide");
            }

            OrdonnanceMedicament ligne = OrdonnanceMedicament.builder()
                    .medicamentId(medicament.getId())
                    .posologie(posologie)
                    .duree(duree.isEmpty() ? null : duree)
                    .quantite(quantite)
                    .build();

            lignes.add(ligne);

            lignesModel.addRow(new Object[]{
                    medicament.getNom(),
                    posologie,
                    duree,
                    quantite
            });

            txtPosologie.setText("");
            txtDuree.setText("");
            txtQuantite.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantité invalide");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void enregistrerOrdonnance() {
        try {
            Long consultationId =
                    Long.parseLong(txtConsultation.getText().trim());

            LocalDate date = LocalDate.parse(txtDate.getText().trim());

            Ordonnance ordonnance = Ordonnance.builder()
                    .consultationId(consultationId)
                    .dateOrdonnance(date)
                    .instructions(txtInstructions.getText().trim())
                    .build();

            controller.creerOrdonnance(ordonnance, lignes);

            JOptionPane.showMessageDialog(this,
                    "Ordonnance enregistrée avec succès !");

            viderFormulaire();
            chargerOrdonnances();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur : " + e.getMessage());
        }
    }

    private void chargerOrdonnances() {
        try {
            ordonnancesModel.setRowCount(0);

            for (Ordonnance ordonnance : controller.afficherOrdonnances()) {
                ordonnancesModel.addRow(new Object[]{
                        ordonnance.getId(),
                        ordonnance.getConsultationId(),
                        ordonnance.getDateOrdonnance(),
                        ordonnance.getInstructions()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de chargement : " + e.getMessage());
        }
    }

    private void supprimerOrdonnance(JTable table) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez une ordonnance");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous supprimer cette ordonnance ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                Long id = Long.parseLong(
                        ordonnancesModel.getValueAt(selectedRow, 0).toString());

                controller.supprimerOrdonnance(id);
                chargerOrdonnances();

                JOptionPane.showMessageDialog(this,
                        "Ordonnance supprimée avec succès");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur : " + e.getMessage());
            }
        }
    }

    private void viderFormulaire() {
        txtConsultation.setText("");
        txtDate.setText(LocalDate.now().toString());
        txtInstructions.setText("");
        txtPosologie.setText("");
        txtDuree.setText("");
        txtQuantite.setText("");

        lignes.clear();
        lignesModel.setRowCount(0);
    }
}
