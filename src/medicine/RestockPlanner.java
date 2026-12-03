package medicine;

import java.util.ArrayList;
import java.util.List;

public class RestockPlanner {

    public static final int MAX_BUDGET = 100_000;

    public Plan findBestPlan(List<Item> items, int budget) {
        if (budget < 0 || budget > MAX_BUDGET) {
            throw new IllegalArgumentException("Budget must be between 0 and " + MAX_BUDGET + ".");
        }

        int[][] bestPriority = new int[items.size() + 1][budget + 1];
        for (int itemIndex = 1; itemIndex <= items.size(); itemIndex++) {
            Item item = items.get(itemIndex - 1);
            for (int availableBudget = 0; availableBudget <= budget; availableBudget++) {
                bestPriority[itemIndex][availableBudget] = bestPriority[itemIndex - 1][availableBudget];
                if (item.cost <= availableBudget) {
                    int priorityWithItem = bestPriority[itemIndex - 1][availableBudget - item.cost]
                            + item.priority;
                    if (priorityWithItem > bestPriority[itemIndex][availableBudget]) {
                        bestPriority[itemIndex][availableBudget] = priorityWithItem;
                    }
                }
            }
        }

        List<Item> selectedItems = new ArrayList<>();
        int remainingBudget = budget;
        for (int itemIndex = items.size(); itemIndex > 0; itemIndex--) {
            if (bestPriority[itemIndex][remainingBudget]
                    != bestPriority[itemIndex - 1][remainingBudget]) {
                Item selected = items.get(itemIndex - 1);
                selectedItems.add(selected);
                remainingBudget -= selected.cost;
            }
        }

        int totalCost = 0;
        for (Item item : selectedItems) {
            totalCost += item.cost;
        }
        return new Plan(selectedItems, totalCost, bestPriority[items.size()][budget]);
    }

    public static class Item {
        private final Medicine medicine;
        private final int cost;
        private final int priority;

        public Item(Medicine medicine, int cost, int priority) {
            if (medicine == null) {
                throw new IllegalArgumentException("Medicine name is required.");
            }
            if (cost <= 0) {
                throw new IllegalArgumentException("Estimated cost must be greater than zero.");
            }
            if (priority <= 0) {
                throw new IllegalArgumentException("Priority must be greater than zero.");
            }
            this.medicine = medicine;
            this.cost = cost;
            this.priority = priority;
        }

        public Medicine getMedicine() {
            return medicine;
        }

        public int getCost() {
            return cost;
        }

        public int getPriority() {
            return priority;
        }
    }

    public static class Plan {
        private final List<Item> selectedItems;
        private final int totalCost;
        private final int totalPriority;

        private Plan(List<Item> selectedItems, int totalCost, int totalPriority) {
            this.selectedItems = new ArrayList<>(selectedItems);
            this.totalCost = totalCost;
            this.totalPriority = totalPriority;
        }

        public List<Item> getSelectedItems() {
            return new ArrayList<>(selectedItems);
        }

        public int getTotalCost() {
            return totalCost;
        }

        public int getTotalPriority() {
            return totalPriority;
        }
    }
}
