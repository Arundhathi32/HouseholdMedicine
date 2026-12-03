package medicine;

public class ExpressionChecker {

    // Check whether brackets in an expression are balanced
    public boolean isBalanced(String expression) {

        CharacterStack stack = new CharacterStack();

        for (int i = 0; i < expression.length(); i++) {

            char ch = expression.charAt(i);

            // Opening brackets
            if (ch == '(' || ch == '{' || ch == '[') {
                stack.push(ch);
            }

            // Closing brackets
            else if (ch == ')' || ch == '}' || ch == ']') {

                if (stack.isEmpty()) {
                    return false;
                }

                char top = stack.pop();

                if (!isMatching(top, ch)) {
                    return false;
                }
            }
        }

        return stack.isEmpty();
    }

    // Check whether opening and closing brackets match
    private boolean isMatching(char opening, char closing) {

        return (opening == '(' && closing == ')')
                || (opening == '{' && closing == '}')
                || (opening == '[' && closing == ']');
    }
}