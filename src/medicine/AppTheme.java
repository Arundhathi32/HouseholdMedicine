package medicine;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.UIManager;

public final class AppTheme {

    public static final Color BACKGROUND = new Color(244, 247, 243);
    public static final Color SURFACE = Color.WHITE;
    public static final Color INK = new Color(29, 48, 43);
    public static final Color MUTED = new Color(102, 119, 112);
    public static final Color BORDER = new Color(219, 228, 221);
    public static final Color PRIMARY = new Color(27, 103, 89);
    public static final Color PRIMARY_HOVER = new Color(20, 83, 72);
    public static final Color NAV_BACKGROUND = new Color(24, 59, 53);
    public static final Color NAV_BUTTON = new Color(37, 78, 69);
    public static final Color NAV_HOVER = new Color(51, 101, 88);
    public static final Color ACCENT = new Color(214, 123, 77);
    public static final Color ALERT_BACKGROUND = new Color(255, 244, 221);
    public static final Color ALERT_TEXT = new Color(125, 78, 20);
    public static final Color TABLE_ALT = new Color(248, 250, 248);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private AppTheme() {
    }

    public static void install() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("Button.focus", BACKGROUND);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("PasswordField.font", BODY_FONT);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("PasswordField.foreground", INK);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", new Color(220, 239, 231));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("TableHeader.font", BODY_BOLD);
        UIManager.put("TableHeader.background", NAV_BACKGROUND);
        UIManager.put("TableHeader.foreground", SURFACE);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageFont", BODY_FONT);
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFont(BODY_BOLD);
        button.setBackground(PRIMARY);
        button.setForeground(SURFACE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setRolloverEnabled(true);
        button.setRolloverIcon(null);
        button.setBorderPainted(false);
        button.getModel().addChangeListener(event ->
                button.setBackground(button.getModel().isRollover() ? PRIMARY_HOVER : PRIMARY));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(BODY_BOLD);
        button.setBackground(SURFACE);
        button.setForeground(PRIMARY);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
    }

    public static void styleNavigationButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBackground(NAV_BUTTON);
        button.setForeground(SURFACE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 13, 10, 10));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setRolloverEnabled(true);
        button.getModel().addChangeListener(event ->
                button.setBackground(button.getModel().isRollover() ? NAV_HOVER : NAV_BUTTON));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(INK);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BODY_FONT);
        comboBox.setForeground(INK);
        comboBox.setBackground(SURFACE);
    }
}
