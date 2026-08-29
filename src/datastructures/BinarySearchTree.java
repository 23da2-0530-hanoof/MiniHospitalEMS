package datastructures;

import model.Patient;
import java.util.ArrayList;
import java.util.List;

public class BinarySearchTree {

    public static class BSTNode {
        private Patient data;
        private BSTNode left;
        private BSTNode right;

        public BSTNode(Patient data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }

        public Patient getData() { return data; }
        public void setData(Patient data) { this.data = data; }

        public BSTNode getLeft() { return left; }
        public void setLeft(BSTNode left) { this.left = left; }

        public BSTNode getRight() { return right; }
        public void setRight(BSTNode right) { this.right = right; }
    }

    private BSTNode root;
    private int size;

    public BinarySearchTree() {
        this.root = null;
        this.size = 0;
    }

    // 1. Insert Patient
    public boolean insert(Patient patient) {
        if (patient == null) return false;
        if (search(patient.getPatientId()) != null) {
            return false; // Duplicate Patient ID not allowed
        }
        root = insertRecursive(root, patient);
        size++;
        return true;
    }

    private BSTNode insertRecursive(BSTNode current, Patient patient) {
        if (current == null) {
            return new BSTNode(patient);
        }
        if (patient.getPatientId() < current.getData().getPatientId()) {
            current.setLeft(insertRecursive(current.getLeft(), patient));
        } else if (patient.getPatientId() > current.getData().getPatientId()) {
            current.setRight(insertRecursive(current.getRight(), patient));
        }
        return current;
    }

    // 2. Search Patient by ID
    public Patient search(int patientId) {
        BSTNode result = searchRecursive(root, patientId);
        return result != null ? result.getData() : null;
    }

    private BSTNode searchRecursive(BSTNode current, int patientId) {
        if (current == null || current.getData().getPatientId() == patientId) {
            return current;
        }
        if (patientId < current.getData().getPatientId()) {
            return searchRecursive(current.getLeft(), patientId);
        }
        return searchRecursive(current.getRight(), patientId);
    }

    // 3. Delete Patient by ID
    public boolean delete(int patientId) {
        if (search(patientId) == null) {
            return false;
        }
        root = deleteRecursive(root, patientId);
        size--;
        return true;
    }

    private BSTNode deleteRecursive(BSTNode current, int patientId) {
        if (current == null) return null;

        if (patientId < current.getData().getPatientId()) {
            current.setLeft(deleteRecursive(current.getLeft(), patientId));
        } else if (patientId > current.getData().getPatientId()) {
            current.setRight(deleteRecursive(current.getRight(), patientId));
        } else {
            // Found node to delete

            // Case 1: Leaf node (no children)
            if (current.getLeft() == null && current.getRight() == null) {
                return null;
            }

            // Case 2: Node with 1 child
            if (current.getLeft() == null) return current.getRight();
            if (current.getRight() == null) return current.getLeft();

            // Case 3: Node with 2 children
            // Find smallest key in right subtree (In-order successor)
            BSTNode minNode = findMin(current.getRight());
            current.setData(minNode.getData());
            current.setRight(deleteRecursive(current.getRight(), minNode.getData().getPatientId()));
        }
        return current;
    }

    private BSTNode findMin(BSTNode node) {
        while (node.getLeft() != null) {
            node = node.getLeft();
        }
        return node;
    }

    // 4. In-Order Traversal (returns patients in ascending order of Patient ID)
    public List<Patient> getInOrderList() {
        List<Patient> list = new ArrayList<>();
        inOrderRecursive(root, list);
        return list;
    }

    private void inOrderRecursive(BSTNode current, List<Patient> list) {
        if (current != null) {
            inOrderRecursive(current.getLeft(), list);
            list.add(current.getData());
            inOrderRecursive(current.getRight(), list);
        }
    }

    public BSTNode getRoot() { return root; }
    public int getSize() { return size; }
    public boolean isEmpty() { return root == null; }

    // JSON export for graphical tree renderer
    public String treeToJSON() {
        if (root == null) return "null";
        return nodeToJSON(root);
    }

    private String nodeToJSON(BSTNode node) {
        if (node == null) return "null";
        return String.format(
            "{\"patient\":%s,\"left\":%s,\"right\":%s}",
            node.getData().toJSON(),
            nodeToJSON(node.getLeft()),
            nodeToJSON(node.getRight())
        );
    }

    public String inOrderToJSON() {
        List<Patient> list = getInOrderList();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i).toJSON());
        }
        sb.append("]");
        return sb.toString();
    }
}
