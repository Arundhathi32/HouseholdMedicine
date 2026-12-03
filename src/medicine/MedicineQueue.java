package medicine;

public class MedicineQueue {

    private Node front;
    private Node rear;

    public MedicineQueue() {
        front = null;
        rear = null;
    }

    // ENQUEUE
    public void enqueue(Medicine medicine) {

        Node newNode = new Node(medicine);

        // If queue is empty
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {

            rear.next = newNode;
            rear = newNode;
        }

        System.out.println("Medicine added to queue successfully.");
    }

    // DEQUEUE
    public Medicine dequeue() {

        if (front == null) {
            System.out.println("Queue is empty.");
            return null;
        }

        Medicine removedMedicine = front.medicine;

        front = front.next;

        // If queue becomes empty
        if (front == null) {
            rear = null;
        }

        return removedMedicine;
    }

    public void removeById(String medicineId) {

        Node previous = null;
        Node current = front;

        while (current != null) {
            if (current.medicine.getMedicineId().equalsIgnoreCase(medicineId)) {
                if (previous == null) {
                    front = current.next;
                } else {
                    previous.next = current.next;
                }

                if (current == rear) {
                    rear = previous;
                }
                return;
            }

            previous = current;
            current = current.next;
        }
    }

    // PEEK
    public Medicine peek() {

        if (front == null) {
            System.out.println("Queue is empty.");
            return null;
        }

        return front.medicine;
    }

    public void clear() {
        front = null;
        rear = null;
    }

    public String toDisplayString() {
        if (front == null) {
            return "No medicines currently need attention.";
        }

        StringBuilder result = new StringBuilder();
        Node current = front;

        while (current != null) {
            result.append(current.medicine.getMedicineName())
                    .append(" - remaining: ")
                    .append(current.medicine.getRemainingQuantity())
                    .append("\n");
            current = current.next;
        }

        return result.toString();
    }

    // DISPLAY QUEUE
    public void display() {

        if (front == null) {
            System.out.println("Queue is empty.");
            return;
        }

        Node current = front;

        System.out.println("\n===== MEDICINE QUEUE =====");

        while (current != null) {

            System.out.println(current.medicine.getMedicineName());

            current = current.next;
        }
    }
}