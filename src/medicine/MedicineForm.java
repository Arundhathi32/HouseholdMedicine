package medicine;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class MedicineForm extends JDialog {

    private static int nextId = 1;
    private final MedicineLinkedList medicineList;
    private final Runnable onSaved;
    private final JTextField name = new JTextField();
        private final JComboBox<String> category = new JComboBox<>(
            new String[]{"Pain relief", "Cold and flu", "Allergy", "Digestive health",
                "Vitamins", "First aid", "Other"});
        private final JTextField otherCategory = new JTextField();
    private final JTextField person = new JTextField();
    private final JTextField quantity = new JTextField();
    private final JTextField remaining = new JTextField();
    private final JTextField purchaseDate = createDateField();
    private final JTextField expiryDate = createDateField();
    private final JTextField storage = new JTextField();
    private final JComboBox<String> prescription = new JComboBox<>(
            new String[]{"Regular", "Prescribed"});
    private final JTextField notes = new JTextField();
    private final JTextField refillDate = createDateField();
    private final JCheckBox noRefill = new JCheckBox("No refill needed");

    public MedicineForm(java.awt.Frame owner, MedicineLinkedList medicineList,
                        Runnable onSaved) {
        super(owner, "Add Medicine", true);
        this.medicineList = medicineList;
        this.onSaved = onSaved;
        setSize(560, 690);
        setLocationRelativeTo(owner);
        styleInputs();
        add(createFormHeader(), BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);
    }

    private void styleInputs() {
        AppTheme.styleTextField(name);
        AppTheme.styleTextField(person);
        AppTheme.styleTextField(quantity);
        AppTheme.styleTextField(remaining);
        AppTheme.styleTextField(storage);
        AppTheme.styleTextField(notes);
        AppTheme.styleComboBox(category);
        AppTheme.styleComboBox(prescription);
        noRefill.setOpaque(false);
    }

    private JPanel createFormHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 20, 14, 20)));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 3));
        text.setOpaque(false);
        JLabel title = new JLabel("Medicine details");
        title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 19));
        title.setForeground(AppTheme.INK);
        JLabel subtitle = new JLabel("Add stock, expiry, and storage information");
        subtitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        subtitle.setForeground(AppTheme.MUTED);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.CENTER);
        return header;
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridLayout(12, 2, 10, 9));
        form.setBackground(AppTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        addRow(form, "Medicine name", name);
        addRow(form, "Category", createCategoryPanel());
        addRow(form, "Person", person);
        addRow(form, "Purchased quantity", quantity);
        addRow(form, "Remaining quantity", remaining);
        addRow(form, "Purchase date", createDatePanel(purchaseDate, null, LocalDate.now()));
        addRow(form, "Expiry date", createDatePanel(expiryDate, LocalDate.now().plusDays(1), null));
        addRow(form, "Storage location", storage);
        addRow(form, "Medicine type", prescription);
        addRow(form, "Notes", notes);
        addRow(form, "Refill date (optional)", createRefillPanel());

        JButton save = new JButton("Save Medicine");
        AppTheme.stylePrimaryButton(save);
        save.addActionListener(event -> saveMedicine());
        form.add(new JLabel());
        form.add(save);
        return form;
    }

    private void addRow(JPanel panel, String label, java.awt.Component input) {
        JLabel text = new JLabel(label);
        text.setFont(AppTheme.BODY_BOLD);
        text.setForeground(AppTheme.MUTED);
        panel.add(text);
        panel.add(input);
    }

    private JTextField createDateField() {
        JTextField field = new JTextField();
        AppTheme.styleTextField(field);
        field.setEditable(false);
        field.setColumns(10);
        return field;
    }

    private JPanel createDatePanel(JTextField field, LocalDate minimumDate, LocalDate maximumDate) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        JButton choose = new JButton("Choose date");
        AppTheme.styleSecondaryButton(choose);
        choose.addActionListener(event -> new CalendarDialog(
                this, field, minimumDate, maximumDate).setVisible(true));
        panel.add(field, BorderLayout.CENTER);
        panel.add(choose, BorderLayout.EAST);
        return panel;
    }

    private JPanel createCategoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setBackground(AppTheme.BACKGROUND);
        otherCategory.setVisible(false);
        AppTheme.styleComboBox(category);
        AppTheme.styleTextField(otherCategory);
        category.addActionListener(event -> {
            boolean otherSelected = "Other".equals(category.getSelectedItem());
            otherCategory.setVisible(otherSelected);
            panel.revalidate();
        });
        panel.add(category, BorderLayout.WEST);
        panel.add(otherCategory, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRefillPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        panel.setBackground(AppTheme.BACKGROUND);
        JButton choose = new JButton("Choose date");
        AppTheme.styleSecondaryButton(choose);
        choose.addActionListener(event -> new CalendarDialog(
            this, refillDate, LocalDate.now(), null).setVisible(true));
        noRefill.addActionListener(event -> {
            refillDate.setEnabled(!noRefill.isSelected());
            choose.setEnabled(!noRefill.isSelected());
            if (noRefill.isSelected()) {
                refillDate.setText("");
            }
        });
        panel.add(refillDate);
        panel.add(choose);
        panel.add(noRefill);
        return panel;
    }

    private void saveMedicine() {
        try {
            String medicineName = required(name, "Medicine name");
            int purchased = readQuantity(quantity, "Purchased quantity");
            int remainingQuantity = readQuantity(remaining, "Remaining quantity");

            if (remainingQuantity > purchased) {
                throw new IllegalArgumentException(
                        "Remaining quantity must be the same as or less than purchased quantity.");
            }

                String selectedCategory = "Other".equals(category.getSelectedItem())
                    ? required(otherCategory, "Other category")
                    : (String) category.getSelectedItem();
                String selectedRefillDate = noRefill.isSelected() ? "" : refillDate.getText().trim();

                Medicine medicine = new Medicine(
                        createId(), medicineName, selectedCategory,
                    required(person, "Person"), purchased, remainingQuantity,
                    required(purchaseDate, "Purchase date"), required(expiryDate, "Expiry date"),
                    required(storage, "Storage location"), (String) prescription.getSelectedItem(),
                    notes.getText().trim(), selectedRefillDate);

            medicineList.insert(medicine);
            onSaved.run();
            dispose();
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Invalid medicine details", JOptionPane.WARNING_MESSAGE);
        }
    }

    private int readQuantity(JTextField field, String label) {
        int value;
        try {
            value = Integer.parseInt(required(field, label));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
        if (value < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }

    private String required(JTextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value;
    }

    private String required(JComboBox<String> field, String label) {
        Object value = field.getSelectedItem();
        if (value == null || value.toString().trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.toString();
    }

    private String createId() {
        String id;
        do {
            id = String.format("MED-%03d", nextId++);
        } while (medicineList.findById(id) != null);
        return id;
    }

    private static class CalendarDialog extends JDialog {

        private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-uuuu");
        private final JTextField target;
        private final LocalDate minimumDate;
        private final LocalDate maximumDate;
        private YearMonth month = YearMonth.now();
        private final JPanel days = new JPanel(new GridLayout(0, 7, 3, 3));
        private final JLabel monthLabel = new JLabel("", JLabel.CENTER);

        CalendarDialog(Window owner, JTextField target,
                       LocalDate minimumDate, LocalDate maximumDate) {
            super(owner, "Choose date", ModalityType.APPLICATION_MODAL);
            this.target = target;
            this.minimumDate = minimumDate;
            this.maximumDate = maximumDate;
            setSize(430, 360);
            setLocationRelativeTo(owner);
            build();
            refreshDays();
        }

        private void build() {
            JPanel content = new JPanel(new BorderLayout(8, 8));
            content.setBackground(AppTheme.BACKGROUND);
            content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JPanel navigation = new JPanel(new BorderLayout());
            JButton previous = new JButton("<");
            JButton next = new JButton(">");
            AppTheme.styleSecondaryButton(previous);
            AppTheme.styleSecondaryButton(next);
            monthLabel.setFont(AppTheme.BODY_BOLD);
            previous.addActionListener(event -> { month = month.minusMonths(1); refreshDays(); });
            next.addActionListener(event -> { month = month.plusMonths(1); refreshDays(); });
            navigation.add(previous, BorderLayout.WEST);
            navigation.add(monthLabel, BorderLayout.CENTER);
            navigation.add(next, BorderLayout.EAST);
            content.add(navigation, BorderLayout.NORTH);
            content.add(days, BorderLayout.CENTER);
            add(content);
        }

        private void refreshDays() {
            monthLabel.setText(month.getMonth() + " " + month.getYear());
            days.removeAll();
            for (DayOfWeek day : DayOfWeek.values()) {
                days.add(new JLabel(day.name().substring(0, 2), JLabel.CENTER));
            }
            LocalDate first = month.atDay(1);
            int offset = first.getDayOfWeek().getValue() - 1;
            for (int i = 0; i < offset; i++) {
                days.add(new JLabel());
            }
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                LocalDate selected = month.atDay(day);
                JButton button = new JButton(Integer.toString(day));
                AppTheme.styleSecondaryButton(button);
                button.setPreferredSize(new java.awt.Dimension(42, 30));
                boolean allowed = (minimumDate == null || !selected.isBefore(minimumDate))
                        && (maximumDate == null || !selected.isAfter(maximumDate));
                button.setEnabled(allowed);
                if (!allowed) {
                    button.setToolTipText("This date cannot be selected");
                }
                if (allowed) {
                    button.addActionListener(event -> {
                        target.setText(selected.format(DATE_FORMAT));
                        dispose();
                    });
                }
                days.add(button);
            }
            days.revalidate();
            days.repaint();
        }
    }
}