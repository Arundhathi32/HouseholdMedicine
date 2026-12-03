package medicine;

class Node {

    Medicine medicine;
    Node next;

    public Node(Medicine medicine) {
        this.medicine = medicine;
        this.next = null;
    }
}