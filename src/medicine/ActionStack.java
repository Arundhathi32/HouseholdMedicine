package medicine;

public class ActionStack {

    private ActionNode top;

    public void push(String action) {
        ActionNode newNode = new ActionNode(action);
        newNode.next = top;
        top = newNode;
    }

    public String pop() {
        if (top == null) {
            return null;
        }

        String action = top.action;
        top = top.next;
        return action;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public String toDisplayString() {
        if (top == null) {
            return "No actions have been recorded yet.";
        }

        StringBuilder result = new StringBuilder();
        ActionNode current = top;
        while (current != null) {
            result.append(current.action).append("\n");
            current = current.next;
        }
        return result.toString();
    }
}