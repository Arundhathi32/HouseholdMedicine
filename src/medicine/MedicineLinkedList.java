package medicine;

import java.util.ArrayList;
import java.util.List;

public class MedicineLinkedList {

    private Node head;

    public MedicineLinkedList() {
        head = null;
    }

    // INSERT MEDICINE
    public void insert(Medicine medicine) {

        Node newNode = new Node(medicine);

        // If list is empty
        if (head == null) {
            head = newNode;
        } else {

            Node current = head;

            // Move to the last node
            while (current.next != null) {
                current = current.next;
            }

            // Add new node at the end
            current.next = newNode;
        }

        System.out.println("Medicine added successfully.");
    }

    // DELETE MEDICINE BY ID
    public Medicine delete(String medicineId) {

        // Check if list is empty
        if (head == null) {
            System.out.println("No medicine records available.");
            return null;
        }

        // Check if first node contains the medicine
        if (head.medicine.getMedicineId().equalsIgnoreCase(medicineId)) {
            Medicine deletedMedicine = head.medicine;
            head = head.next;
            System.out.println("Medicine deleted successfully.");
            return deletedMedicine;
        }

        Node current = head;

        // Search for the medicine
        while (current.next != null) {

            if (current.next.medicine.getMedicineId()
                    .equalsIgnoreCase(medicineId)) {

                Medicine deletedMedicine = current.next.medicine;
                current.next = current.next.next;

                System.out.println("Medicine deleted successfully.");
                return deletedMedicine;
            }

            current = current.next;
        }

        System.out.println("Medicine ID not found.");
        return null;
    }

    public Medicine findById(String medicineId) {

        Node current = head;

        while (current != null) {
            if (current.medicine.getMedicineId().equalsIgnoreCase(medicineId)) {
                return current.medicine;
            }
            current = current.next;
        }

        return null;
    }

    public List<Medicine> toList() {
        List<Medicine> medicines = new ArrayList<>();
        Node current = head;

        while (current != null) {
            medicines.add(current.medicine);
            current = current.next;
        }

        return medicines;
    }

    // TRAVERSE AND DISPLAY ALL MEDICINES
    public void traverse() {

        if (head == null) {
            System.out.println("No medicine records available.");
            return;
        }

        Node current = head;

        System.out.println("\n===== MEDICINE RECORDS =====");

        while (current != null) {

            System.out.println(current.medicine);
            System.out.println("----------------------------");

            current = current.next;
        }
    }
}