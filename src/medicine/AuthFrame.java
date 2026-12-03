package medicine;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class AuthFrame extends JFrame {

    private static final String LOGIN = "login";
    private static final String REGISTER = "register";
    private final Map<String, String> accounts = new HashMap<>();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    public AuthFrame() {
        setTitle("Household Medicine Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 470);
        setLocationRelativeTo(null);
        setResizable(false);

        cardPanel.add(createLoginPanel(), LOGIN);
        cardPanel.add(createRegisterPanel(), REGISTER);
        add(cardPanel);
    }

    private JPanel createLoginPanel() {
        JPanel panel = createPage("Welcome back", "Login to manage your household medicines");
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JPanel fields = createFields(username, password);
        JButton login = createPrimaryButton("Login");
        JButton register = createLinkButton("Create an account");

        login.addActionListener(event -> {
            String savedPassword = accounts.get(username.getText().trim());
            String enteredPassword = new String(password.getPassword());

            if (savedPassword != null && savedPassword.equals(enteredPassword)) {
                dispose();
                new MedicineDashboard(username.getText().trim()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Incorrect username or password.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        register.addActionListener(event -> cards.show(cardPanel, REGISTER));

        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        linkRow.setOpaque(false);
        linkRow.add(new JLabel("New user?"));
        linkRow.add(register);
        addComponentRow(fields, login, 2);
        addComponentRow(fields, linkRow, 3);
        panel.add(fields, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = createPage("Create your account", "Use a username and password to get started");
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();
        JPanel fields = createFields(username, password);
        addField(fields, "Confirm password", confirmPassword, 2);
        JButton register = createPrimaryButton("Register");
        JButton login = createLinkButton("Already registered? Login");

        register.addActionListener(event -> {
            String name = username.getText().trim();
            String firstPassword = new String(password.getPassword());
            String secondPassword = new String(confirmPassword.getPassword());

            if (name.isEmpty() || firstPassword.isEmpty()) {
                showMessage("Username and password are required.", "Missing details");
            } else if (accounts.containsKey(name)) {
                showMessage("That username already exists.", "Registration failed");
            } else if (!firstPassword.equals(secondPassword)) {
                showMessage("Passwords do not match.", "Registration failed");
            } else {
                accounts.put(name, firstPassword);
                username.setText("");
                password.setText("");
                confirmPassword.setText("");
                showMessage("Registration successful. Please login.", "Account created");
                cards.show(cardPanel, LOGIN);
            }
        });
        login.addActionListener(event -> cards.show(cardPanel, LOGIN));

        addButtonRow(fields, register, 3);
        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        linkRow.setOpaque(false);
        linkRow.add(login);
        addComponentRow(fields, linkRow, 4);
        panel.add(fields, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPage(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(20, 15));
        page.setBackground(AppTheme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(32, 48, 28, 48));

        JPanel heading = new JPanel(new GridLayout(2, 1));
        heading.setOpaque(false);
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titleLabel.setForeground(AppTheme.INK);
        JLabel subtitleLabel = new JLabel(subtitle, JLabel.CENTER);
        subtitleLabel.setForeground(AppTheme.MUTED);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        heading.add(titleLabel);
        heading.add(subtitleLabel);
        page.add(heading, BorderLayout.NORTH);
        return page;
    }

    private JPanel createFields(JTextField username, JPasswordField password) {
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(AppTheme.SURFACE);
        fields.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        addField(fields, "Username", username, 0);
        addField(fields, "Password", password, 1);
        return fields;
    }

    private void addField(JPanel panel, String label, JTextField field, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0.3;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(AppTheme.BODY_BOLD);
        fieldLabel.setForeground(AppTheme.MUTED);
        panel.add(fieldLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 0.7;
        AppTheme.styleTextField(field);
        field.setPreferredSize(new Dimension(205, 36));
        panel.add(field, constraints);
    }

    private void addButtonRow(JPanel panel, JButton button, int row) {
        addComponentRow(panel, button, row);
    }

    private void addComponentRow(JPanel panel, java.awt.Component component, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(5, 5, 5, 5);
        panel.add(component, constraints);
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        AppTheme.stylePrimaryButton(button);
        return button;
    }

    private JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setForeground(AppTheme.PRIMARY);
        button.setFont(AppTheme.BODY_BOLD);
        button.setFocusPainted(false);
        return button;
    }

    private void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

}