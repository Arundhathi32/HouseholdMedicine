package medicine;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class RestockPlannerDialog extends JDialog {

    private final List<Medicine> medicines;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Select", "Medicine", "Person", "Remaining", "Estimated cost", "Priority (1-10)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 0 || column == 4 || column == 5;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Boolean.class : String.class;
        }
    };
    private final JTable candidateTable = new JTable(tableModel);
    private final JTextField budgetField = new JTextField(10);

    public RestockPlannerDialog(Frame owner, List<Medicine> medicines) {
        super(owner, "Plan Restock Budget", true);
        this.medicines = new ArrayList<>(medicines);
        setSize(780, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(AppTheme.BACKGROUND);
        add(createInstructions(), BorderLayout.NORTH);
        add(createCandidateTable(), BorderLayout.CENTER);
        add(createControls(), BorderLayout.SOUTH);
        populateTable();
    }

    private JPanel createInstructions() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AppTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));
        JLabel instruction = new JLabel(
            "Select medicines you plan to replenish, then enter an estimated cost and your priority.");
        instruction.setFont(AppTheme.BODY_BOLD);
        JLabel note = new JLabel("The plan is temporary and will not change your medicine records.");
        note.setForeground(AppTheme.MUTED);
        panel.add(instruction, BorderLayout.NORTH);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane createCandidateTable() {
        candidateTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        candidateTable.setRowHeight(32);
        candidateTable.setShowVerticalLines(false);
        candidateTable.setGridColor(AppTheme.BORDER);
        candidateTable.setSelectionBackground(new java.awt.Color(220, 239, 231));
        candidateTable.setSelectionForeground(AppTheme.INK);
        candidateTable.getColumnModel().getColumn(0).setMaxWidth(60);
        candidateTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        candidateTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        candidateTable.getColumnModel().getColumn(3).setPreferredWidth(85);
        candidateTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        candidateTable.getColumnModel().getColumn(5).setPreferredWidth(115);
        JScrollPane scrollPane = new JScrollPane(candidateTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        return scrollPane;
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        controls.setBackground(AppTheme.SURFACE);
        controls.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 8));
        controls.add(new JLabel("Budget (whole-number units):"));
        AppTheme.styleTextField(budgetField);
        controls.add(budgetField);

        JButton plan = new JButton("Build Plan");
        AppTheme.stylePrimaryButton(plan);
        plan.addActionListener(event -> buildPlan());
        controls.add(plan);

        JButton close = new JButton("Close");
        AppTheme.styleSecondaryButton(close);
        close.addActionListener(event -> dispose());
        controls.add(close);
        return controls;
    }

    private void populateTable() {
        for (Medicine medicine : medicines) {
            tableModel.addRow(new Object[]{
                    Boolean.FALSE,
                    medicine.getMedicineName(),
                    medicine.getPerson(),
                    medicine.getRemainingQuantity(),
                    "",
                    ""
            });
        }
    }

    private void buildPlan() {
        if (candidateTable.isEditing()) {
            candidateTable.getCellEditor().stopCellEditing();
        }

        try {
            int budget = parseInteger(budgetField.getText(), "Budget");
            if (budget < 0 || budget > RestockPlanner.MAX_BUDGET) {
                throw new IllegalArgumentException("Budget must be between 0 and "
                        + RestockPlanner.MAX_BUDGET + ".");
            }

            List<RestockPlanner.Item> selectedItems = new ArrayList<>();
            for (int row = 0; row < medicines.size(); row++) {
                if (!Boolean.TRUE.equals(tableModel.getValueAt(row, 0))) {
                    continue;
                }

                int cost = parseInteger(String.valueOf(tableModel.getValueAt(row, 4)),
                        "Estimated cost for " + medicines.get(row).getMedicineName());
                int priority = parseInteger(String.valueOf(tableModel.getValueAt(row, 5)),
                        "Priority for " + medicines.get(row).getMedicineName());
                if (priority < 1 || priority > 10) {
                    throw new IllegalArgumentException("Priority must be between 1 and 10.");
                }
                selectedItems.add(new RestockPlanner.Item(medicines.get(row), cost, priority));
            }

            if (selectedItems.isEmpty()) {
                throw new IllegalArgumentException("Select at least one medicine to include in the plan.");
            }

            RestockPlanner.Plan result = new RestockPlanner().findBestPlan(selectedItems, budget);
            showPlan(result, budget);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Check planner details", JOptionPane.WARNING_MESSAGE);
        }
    }

    private int parseInteger(String text, String label) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    private void showPlan(RestockPlanner.Plan plan, int budget) {
        StringBuilder message = new StringBuilder();
        if (plan.getSelectedItems().isEmpty()) {
            message.append("None of the selected medicines fit within the budget.\n");
        } else {
            message.append("Suggested medicines:\n");
            for (RestockPlanner.Item item : plan.getSelectedItems()) {
                Medicine medicine = item.getMedicine();
                message.append("- ").append(medicine.getMedicineName())
                        .append(" (ID: ").append(medicine.getMedicineId())
                        .append(", cost: ").append(item.getCost())
                        .append(", priority: ").append(item.getPriority()).append(")\n");
            }
        }
        message.append("\nEstimated total: ").append(plan.getTotalCost())
                .append(" / ").append(budget)
                .append("\nTotal priority: ").append(plan.getTotalPriority());

        JOptionPane.showMessageDialog(this, message.toString(),
                "Suggested Restock Plan", JOptionPane.INFORMATION_MESSAGE);
    }
}
