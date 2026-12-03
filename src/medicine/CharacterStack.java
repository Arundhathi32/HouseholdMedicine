package medicine;

public class CharacterStack {

    private CharacterNode top;

    public void push(char value) {
        CharacterNode newNode = new CharacterNode(value);
        newNode.next = top;
        top = newNode;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public char pop() {
        if (top == null) {
            throw new IllegalStateException("Stack is empty.");
        }

        char value = top.value;
        top = top.next;
        return value;
    }
}