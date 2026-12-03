package medicine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class MedicineRelationshipGraph {

    private final Map<String, Medicine> medicinesById = new HashMap<>();
    private final Map<String, Set<String>> adjacencyList = new HashMap<>();

    public void build(List<Medicine> medicines) {
        medicinesById.clear();
        adjacencyList.clear();

        for (Medicine medicine : medicines) {
            String id = medicine.getMedicineId();
            medicinesById.put(id, medicine);
            adjacencyList.put(id, new LinkedHashSet<>());
        }

        for (int firstIndex = 0; firstIndex < medicines.size(); firstIndex++) {
            Medicine first = medicines.get(firstIndex);
            for (int secondIndex = firstIndex + 1; secondIndex < medicines.size(); secondIndex++) {
                Medicine second = medicines.get(secondIndex);
                if (sameValue(first.getPerson(), second.getPerson())
                        || sameValue(first.getCategory(), second.getCategory())) {
                    adjacencyList.get(first.getMedicineId()).add(second.getMedicineId());
                    adjacencyList.get(second.getMedicineId()).add(first.getMedicineId());
                }
            }
        }
    }

    public List<Medicine> breadthFirstSearch(String startingMedicineId) {
        List<Medicine> result = new ArrayList<>();
        if (!adjacencyList.containsKey(startingMedicineId)) {
            return result;
        }

        Queue<String> pending = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        pending.add(startingMedicineId);
        visited.add(startingMedicineId);

        while (!pending.isEmpty()) {
            String currentId = pending.remove();
            result.add(medicinesById.get(currentId));
            for (String neighborId : adjacencyList.get(currentId)) {
                if (visited.add(neighborId)) {
                    pending.add(neighborId);
                }
            }
        }
        return result;
    }

    private boolean sameValue(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }
}