package medicine;

import java.util.ArrayList;
import java.util.List;

public class MedicineNameTree {

    private TreeNode root;

    public void insert(Medicine medicine) {
        root = insert(root, medicine);
    }

    private TreeNode insert(TreeNode current, Medicine medicine) {
        if (current == null) {
            return new TreeNode(medicine.getMedicineName(), medicine);
        }

        int comparison = medicine.getMedicineName().compareToIgnoreCase(current.name);
        if (comparison < 0) {
            current.left = insert(current.left, medicine);
        } else if (comparison > 0) {
            current.right = insert(current.right, medicine);
        } else {
            current.medicines.add(medicine);
        }
        return current;
    }

    public List<Medicine> searchByName(String name) {
        TreeNode current = root;
        while (current != null) {
            int comparison = name.compareToIgnoreCase(current.name);
            if (comparison == 0) {
                return new ArrayList<>(current.medicines);
            }
            current = comparison < 0 ? current.left : current.right;
        }
        return new ArrayList<>();
    }

    public List<Medicine> inorder() {
        List<Medicine> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }

    public List<Medicine> preorder() {
        List<Medicine> result = new ArrayList<>();
        preorder(root, result);
        return result;
    }

    public List<Medicine> postorder() {
        List<Medicine> result = new ArrayList<>();
        postorder(root, result);
        return result;
    }

    private void inorder(TreeNode node, List<Medicine> result) {
        if (node == null) {
            return;
        }
        inorder(node.left, result);
        result.addAll(node.medicines);
        inorder(node.right, result);
    }

    private void preorder(TreeNode node, List<Medicine> result) {
        if (node == null) {
            return;
        }
        result.addAll(node.medicines);
        preorder(node.left, result);
        preorder(node.right, result);
    }

    private void postorder(TreeNode node, List<Medicine> result) {
        if (node == null) {
            return;
        }
        postorder(node.left, result);
        postorder(node.right, result);
        result.addAll(node.medicines);
    }

    private static class TreeNode {
        private final String name;
        private final List<Medicine> medicines = new ArrayList<>();
        private TreeNode left;
        private TreeNode right;

        private TreeNode(String name, Medicine medicine) {
            this.name = name;
            medicines.add(medicine);
        }
    }
}