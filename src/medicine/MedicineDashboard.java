package medicine;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class MedicineDashboard extends JFrame {

    private final MedicineLinkedList medicineList = new MedicineLinkedList();
    private final MedicineQueue attentionQueue = new MedicineQueue();
    private final ActionStack recentActions = new ActionStack();
    private final MedicineRelationshipGraph relationshipGraph = new MedicineRelationshipGraph();
    private MedicineNameTree medicineTree = new MedicineNameTree();
    private List<Medicine> displayedMedicines = new ArrayList<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Name", "Category", "Person", "Remaining", "Expiry", "Location"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable medicineTable = new JTable(tableModel);
    private final JLabel expiryReminder = new JLabel();
    private final JLabel tableStatus = new JLabel("All medicines");
    private final JPanel expiryBanner = new JPanel(new BorderLayout());

    public MedicineDashboard(String username) {
        setTitle("Household Medicine Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BACKGROUND);
        root.add(createActions(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(AppTheme.BACKGROUND);
        workspace.add(createHeader(username), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(AppTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        content.add(createReminderPanel(), BorderLayout.NORTH);
        content.add(createTable(), BorderLayout.CENTER);
        workspace.add(content, BorderLayout.CENTER);
        root.add(workspace, BorderLayout.CENTER);
        setContentPane(root);
        refreshTable();
    }

    private JPanel createHeader(String username) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                BorderFactory.createEmptyBorder(18, 24, 18, 24)));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Medicine inventory");
        title.setForeground(AppTheme.INK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = new JLabel("Household stock and expiry overview");
        subtitle.setForeground(AppTheme.MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(3));
        titleBlock.add(subtitle);

        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        account.setOpaque(false);
        JLabel user = new JLabel("Signed in as  " + username);
        user.setForeground(AppTheme.PRIMARY);
        user.setFont(AppTheme.BODY_BOLD);
        account.add(user);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private JPanel createReminderPanel() {
        expiryBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        expiryReminder.setFont(AppTheme.BODY_BOLD);
        expiryBanner.add(expiryReminder, BorderLayout.CENTER);
        return expiryBanner;
    }

    private JPanel createTable() {
        medicineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        medicineTable.setRowHeight(34);
        medicineTable.setFillsViewportHeight(true);
        medicineTable.setShowVerticalLines(false);
        medicineTable.setShowHorizontalLines(true);
        medicineTable.setGridColor(AppTheme.BORDER);
        medicineTable.setSelectionBackground(new Color(220, 239, 231));
        medicineTable.setSelectionForeground(AppTheme.INK);
        medicineTable.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader tableHeader = medicineTable.getTableHeader();
        tableHeader.setPreferredSize(new Dimension(tableHeader.getPreferredSize().width, 38));
        tableHeader.setReorderingAllowed(false);
        tableHeader.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);
                label.setBackground(AppTheme.NAV_BACKGROUND);
                label.setForeground(Color.WHITE);
                label.setFont(AppTheme.BODY_BOLD);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
                label.setHorizontalAlignment(JLabel.LEFT);
                return label;
            }
        });
        medicineTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);
                if (!selected) {
                    label.setBackground(row % 2 == 0 ? AppTheme.SURFACE : AppTheme.TABLE_ALT);
                    label.setForeground(AppTheme.INK);
                }
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
                return label;
            }
        });

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(AppTheme.BACKGROUND);
        panel.add(tableStatus, BorderLayout.NORTH);
        tableStatus.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableStatus.setForeground(AppTheme.INK);
        JScrollPane scrollPane = new JScrollPane(medicineTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scrollPane.getViewport().setBackground(AppTheme.SURFACE);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActions() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppTheme.NAV_BACKGROUND);
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 16, 14));
        sidebar.setPreferredSize(new Dimension(226, 0));

        JLabel brand = new JLabel("HOUSEHOLD MEDICINE");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 15));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        JLabel brandSubtitle = new JLabel("INVENTORY MANAGER");
        brandSubtitle.setForeground(new Color(178, 204, 194));
        brandSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        brandSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(brandSubtitle);
        sidebar.add(Box.createVerticalStrut(22));

        addSidebarHeading(sidebar, "INVENTORY");
        sidebar.add(createNavigationButton("Add Medicine", this::showAddMedicineDialog, true));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Delete Selected", this::deleteSelectedMedicine, false));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Show All Medicines", this::refreshTable, false));

        addSidebarHeading(sidebar, "FIND AND ORGANIZE");
        sidebar.add(createNavigationButton("Search Medicines", this::searchMedicines, false));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Sort Medicines", this::sortMedicines, false));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Browse Traversals", this::browseTreeTraversal, false));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Related Medicines", this::showRelatedMedicines, false));

        addSidebarHeading(sidebar, "PLANNING AND ACTIVITY");
        sidebar.add(createNavigationButton("Plan Restock Budget", this::showRestockPlanner, false));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Medicine Alerts", this::showAttentionQueue, false));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createNavigationButton("Recent Actions", this::showRecentActions, false));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(createNavigationButton("Logout", this::logout, false));
        return sidebar;
    }

    private void addSidebarHeading(JPanel sidebar, String text) {
        JLabel heading = new JLabel(text);
        heading.setForeground(new Color(178, 204, 194));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(16, 2, 7, 0));
        sidebar.add(heading);
    }

    private JButton createNavigationButton(String text, Runnable action, boolean primary) {
        JButton button = new JButton(text);
        if (primary) {
            AppTheme.stylePrimaryButton(button);
        } else {
            AppTheme.styleNavigationButton(button);
        }
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(198, 38));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.addActionListener(event -> action.run());
        return button;
    }

    private void refreshTable() {
        List<Medicine> allMedicines = medicineList.toList();
        medicineTree = new MedicineNameTree();
        for (Medicine medicine : allMedicines) {
            medicineTree.insert(medicine);
        }
        relationshipGraph.build(allMedicines);
        displayMedicines(allMedicines);
        tableStatus.setText("All medicines");
        updateExpiryReminder();
    }

    private void displayMedicines(List<Medicine> medicines) {
        displayedMedicines = new ArrayList<>(medicines);
        tableModel.setRowCount(0);
        for (Medicine medicine : medicines) {
            tableModel.addRow(new Object[]{
                    medicine.getMedicineName(), medicine.getCategory(),
                    medicine.getPerson(), medicine.getRemainingQuantity(),
                    medicine.getExpiryDate(), medicine.getStorageLocation()
            });
        }
    }

    private void browseTreeTraversal() {
        String[] choices = {
                "Alphabetical (Inorder)",
                "Parent first (Preorder)",
                "Children first (Postorder)"
        };
        String choice = (String) javax.swing.JOptionPane.showInputDialog(
                this,
                "Choose how to browse the medicine records:",
                "Browse Medicines",
                javax.swing.JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                choices[0]);

        if (choice == null) {
            return;
        }

        List<Medicine> result;
        if (choices[0].equals(choice)) {
            result = medicineTree.inorder();
        } else if (choices[1].equals(choice)) {
            result = medicineTree.preorder();
        } else {
            result = medicineTree.postorder();
        }

        displayMedicines(result);
        tableStatus.setText("Showing " + choice + " order");
    }

    private void searchMedicines() {
        String query = javax.swing.JOptionPane.showInputDialog(this,
                "Search by medicine name, category, person, or location:\n"
                        + "You may use brackets, for example (pain relief)",
                "Search Medicines", javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (query == null) {
            return;
        }

        ExpressionChecker checker = new ExpressionChecker();
        if (!checker.isBalanced(query)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "The search expression has unmatched brackets.", "Invalid search",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        String searchText = query.replace("(", "").replace(")", "").trim();
        if (searchText.isEmpty()) {
            refreshTable();
            return;
        }

        List<Medicine> sorted = new ArrayList<>(medicineList.toList());
        MedicineSearchSortUtil.insertionSortByName(sorted);

        List<Medicine> matches = new ArrayList<>();
        int exactIndex = MedicineSearchSortUtil.binarySearchByName(sorted, searchText);
        if (exactIndex >= 0) {
            matches = findAllNameMatches(sorted, searchText);
        } else {
            matches = MedicineSearchSortUtil.searchContainsIgnoreCase(sorted, searchText);
        }

        displayMedicines(matches);
        tableStatus.setText("Search results for: " + searchText);
        if (matches.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No medicines matched your search.", "Search Medicines",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private List<Medicine> findAllNameMatches(List<Medicine> sortedMedicines, String targetName) {
        List<Medicine> matches = new ArrayList<>();
        String target = targetName.trim().toLowerCase();
        int index = MedicineSearchSortUtil.binarySearchByName(sortedMedicines, targetName);
        if (index < 0) {
            return matches;
        }

        int left = index;
        while (left > 0 && sortedMedicines.get(left - 1).getMedicineName().equalsIgnoreCase(sortedMedicines.get(index).getMedicineName())) {
            left--;
        }

        int right = index;
        while (right + 1 < sortedMedicines.size()
                && sortedMedicines.get(right + 1).getMedicineName().equalsIgnoreCase(sortedMedicines.get(index).getMedicineName())) {
            right++;
        }

        for (int i = left; i <= right; i++) {
            matches.add(sortedMedicines.get(i));
        }
        return matches;
    }

    private void sortMedicines() {
        String[] options = {"Name", "Expiry date"};
        String choice = (String) javax.swing.JOptionPane.showInputDialog(
                this,
                "Choose how to sort the medicines:",
                "Sort Medicines",
                javax.swing.JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == null) {
            return;
        }

        List<Medicine> medicines = new ArrayList<>(medicineList.toList());
        if ("Name".equals(choice)) {
            MedicineSearchSortUtil.insertionSortByName(medicines);
        } else {
            MedicineSearchSortUtil.insertionSortByExpiry(medicines);
        }

        displayMedicines(medicines);
        tableStatus.setText("Sorted by " + choice.toLowerCase());
        javax.swing.JOptionPane.showMessageDialog(this,
                "Medicines sorted by " + choice.toLowerCase() + ".",
                "Sort Medicines",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateExpiryReminder() {
        StringBuilder reminders = new StringBuilder("Expiry reminder: ");
        LocalDate today = LocalDate.now();
        boolean hasReminder = false;

        for (Medicine medicine : medicineList.toList()) {
            try {
                LocalDate expiry = LocalDate.parse(medicine.getExpiryDate(),
                        DateTimeFormatter.ofPattern("dd-MM-uuuu"));
                long days = ChronoUnit.DAYS.between(today, expiry);
                if (days >= 0 && days <= 5) {
                    if (hasReminder) {
                        reminders.append(" | ");
                    }
                    if (days == 0) {
                        reminders.append(medicine.getMedicineName()).append(" expires today");
                    } else {
                        reminders.append(medicine.getMedicineName()).append(" expires in ")
                                .append(days).append(days == 1 ? " day" : " days");
                    }
                    hasReminder = true;
                }
            } catch (DateTimeParseException exception) {
                // Dates are selected through the calendar form.
            }
        }

        expiryReminder.setText(hasReminder
                ? reminders.toString()
                : "No expiry reminders in the next 5 days.");
    }

    private void showAddMedicineDialog() {
        new MedicineForm(this, medicineList, () -> {
            List<Medicine> medicines = medicineList.toList();
            Medicine added = medicines.get(medicines.size() - 1);
            recentActions.push("Added: " + added.getMedicineName());
            refreshTable();
        }).setVisible(true);
    }

    private void deleteSelectedMedicine() {
        int row = medicineTable.getSelectedRow();
        if (row < 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Select a medicine from the table first.", "No medicine selected",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        Medicine selected = displayedMedicines.get(row);
        medicineList.delete(selected.getMedicineId());
        recentActions.push("Deleted: " + selected.getMedicineName());
        refreshTable();
    }

    private void showAttentionQueue() {
        attentionQueue.clear();
        for (Medicine medicine : medicineList.toList()) {
            if (medicine.getRemainingQuantity() <= 2 || expiresWithinThirtyDays(medicine)) {
                attentionQueue.enqueue(medicine);
            }
        }
        javax.swing.JOptionPane.showMessageDialog(this,
                attentionQueue.toDisplayString(), "Medicine Alerts",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRecentActions() {
        javax.swing.JOptionPane.showMessageDialog(this,
                recentActions.toDisplayString(),
                "Recent Actions", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRestockPlanner() {
        List<Medicine> medicines = medicineList.toList();
        if (medicines.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Add medicines before creating a restock plan.",
                    "Restock Planner", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new RestockPlannerDialog(this, medicines).setVisible(true);
    }

        private void showRelatedMedicines() {
        int row = medicineTable.getSelectedRow();
        if (row < 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Select a medicine from the table first.", "No medicine selected",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        Medicine selected = displayedMedicines.get(row);
        List<Medicine> connected = relationshipGraph.breadthFirstSearch(selected.getMedicineId());
        connected.removeIf(medicine -> medicine.getMedicineId().equals(selected.getMedicineId()));
        if (connected.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "No other medicines are linked by the same person or category.",
                "Related Medicines", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder message = new StringBuilder("Medicines related to ")
            .append(selected.getMedicineName()).append(":\n");
        for (Medicine medicine : connected) {
            message.append("- ").append(medicine.getMedicineName())
                .append(" ( ").append(medicine.getPerson())
                .append(" / ").append(medicine.getCategory()).append(" )\n");
        }
        javax.swing.JOptionPane.showMessageDialog(this, message.toString(),
            "Related Medicines", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }

    private void logout() {
        dispose();
        new AuthFrame().setVisible(true);
    }

    private boolean expiresWithinThirtyDays(Medicine medicine) {
        try {
            LocalDate expiry = LocalDate.parse(medicine.getExpiryDate(),
                    DateTimeFormatter.ofPattern("d-M-uuuu"));
            LocalDate today = LocalDate.now();
            return !expiry.isBefore(today) && !expiry.isAfter(today.plusDays(30));
        } catch (DateTimeParseException exception) {
            return false;
        }
    }
}