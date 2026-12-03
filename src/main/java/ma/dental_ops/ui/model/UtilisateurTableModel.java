package ma.dental_ops.ui.model;

import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.dto.utilisateur.UtilisateurDto;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Modèle de la table des comptes (E-12). L'état est écrit en texte, pas seulement en couleur. */
public class UtilisateurTableModel extends AbstractTableModel {

    private static final String[] COLONNES = {"Nom", "Login", "E-mail", "Téléphone", "Rôle", "État"};

    private final List<UtilisateurDto> comptes = new ArrayList<>();

    public void setComptes(List<UtilisateurDto> nouveaux) {
        comptes.clear();
        comptes.addAll(nouveaux);
        fireTableDataChanged();
    }

    public UtilisateurDto getCompte(int ligne) {
        return ligne < 0 || ligne >= comptes.size() ? null : comptes.get(ligne);
    }

    @Override
    public int getRowCount() {
        return comptes.size();
    }

    @Override
    public int getColumnCount() {
        return COLONNES.length;
    }

    @Override
    public String getColumnName(int colonne) {
        return COLONNES[colonne];
    }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        UtilisateurDto c = comptes.get(ligne);
        return switch (colonne) {
            case 0 -> c.nomComplet();
            case 1 -> c.login();
            case 2 -> c.email();
            case 3 -> c.telephone() == null ? "" : c.telephone();
            case 4 -> libelle(c.role());
            case 5 -> c.actif() ? "Actif" : "Désactivé";
            default -> "";
        };
    }

    public static String libelle(StatutUtilisateur role) {
        if (role == null) {
            return "";
        }
        return switch (role) {
            case MEDECIN -> "Médecin";
            case SECRETAIRE -> "Secrétaire";
        };
    }
}
