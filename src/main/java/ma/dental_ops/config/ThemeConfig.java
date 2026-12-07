package ma.dental_ops.config;

import com.formdev.flatlaf.FlatLightLaf;
import ma.dental_ops.ui.view.charte.Charte;

import javax.swing.UIManager;

/**
 * Thème global de l'application (T15 / SCRUM-153) : FlatLaf clair, angles
 * arrondis de 10 px et couleurs de la charte DentalSoft.
 * À appeler une seule fois, au démarrage, avant de créer la première fenêtre.
 */
public final class ThemeConfig {

    private static final int ARRONDI = 10;

    private ThemeConfig() {
        // Classe utilitaire
    }

    public static void appliquer() {
        FlatLightLaf.setup();

        UIManager.put("defaultFont", Charte.TEXTE_NORMAL);

        // Angles arrondis
        UIManager.put("Component.arc", ARRONDI);
        UIManager.put("Button.arc", ARRONDI);
        UIManager.put("TextComponent.arc", ARRONDI);
        UIManager.put("ScrollBar.thumbArc", ARRONDI);
        UIManager.put("Button.focusWidth", 0);
        UIManager.put("Component.focusWidth", 1);

        // Couleurs de la charte
        UIManager.put("Panel.background", Charte.FOND);
        UIManager.put("Label.foreground", Charte.TEXTE);
        UIManager.put("Component.accentColor", Charte.TURQUOISE);
        UIManager.put("Component.focusColor", Charte.TURQUOISE);
        UIManager.put("Component.borderColor", Charte.BORDURE);
        UIManager.put("Button.default.background", Charte.TURQUOISE);
        UIManager.put("Button.default.foreground", Charte.BLANC);
        // Bouton par défaut (OK des messages) : rester lisible quand il a le focus ou au survol
        UIManager.put("Button.default.focusedBackground", Charte.TURQUOISE);
        UIManager.put("Button.default.hoverBackground", Charte.TURQUOISE_FONCE);
        UIManager.put("Button.default.pressedBackground", Charte.PETROLE);
        UIManager.put("Button.default.borderColor", Charte.TURQUOISE);
        UIManager.put("Button.default.focusedBorderColor", Charte.TURQUOISE_FONCE);
        UIManager.put("Button.default.focusColor", Charte.TURQUOISE_CLAIR);
        UIManager.put("Button.default.boldText", true);
        UIManager.put("Table.selectionBackground", Charte.TURQUOISE_CLAIR);
        UIManager.put("Table.selectionForeground", Charte.TEXTE);
        UIManager.put("TableHeader.background", Charte.TURQUOISE_CLAIR);
        UIManager.put("TableHeader.foreground", Charte.PETROLE);
    }
}
