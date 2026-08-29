package test.datastructures;

import datastructures.BinarySearchTree;
import model.Patient;
import java.util.List;

public class BinarySearchTreeTest {

    public static void runTests() {
        System.out.println("Running BinarySearchTree Tests...");
        testInsertionAndSearch();
        testDuplicateInsertion();
        testDeletionLeafNode();
        testDeletionOneChildNode();
        testDeletionTwoChildrenNode();
        testInOrderTraversal();
        testJSONRepresentation();
        testNullAndEmptyCases();
        System.out.println("  [OK] BinarySearchTree tests passed.\n");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("BST Test Failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError("BST Test Failed: " + message + " | Expected: " + expected + ", Actual: " + actual);
    }

    private static void testInsertionAndSearch() {
        BinarySearchTree bst = new BinarySearchTree();
        Patient p1 = new Patient(102, "Alice Smith", 34, "555-0101", "Arrhythmia", "Urgent");
        Patient p2 = new Patient(101, "Bob Jones", 45, "555-0102", "Chest Pain", "Critical");
        Patient p3 = new Patient(105, "Charlie Brown", 29, "555-0103", "Fracture", "Standard");

        assertTrue(bst.insert(p1), "Should insert patient 102");
        assertTrue(bst.insert(p2), "Should insert patient 101");
        assertTrue(bst.insert(p3), "Should insert patient 105");

        assertEquals(3, bst.getSize(), "BST size should be 3");

        Patient found = bst.search(101);
        assertTrue(found != null, "Patient 101 should be found");
        assertEquals("Bob Jones", found.getPatientName(), "Patient name should match");

        Patient notFound = bst.search(999);
        assertTrue(notFound == null, "Non-existent patient should return null");
    }

    private static void testDuplicateInsertion() {
        BinarySearchTree bst = new BinarySearchTree();
        Patient p1 = new Patient(101, "Alice Smith", 34, "555-0101", "Arrhythmia", "Urgent");
        Patient pDuplicate = new Patient(101, "Duplicate Alice", 34, "555-0101", "Arrhythmia", "Urgent");

        assertTrue(bst.insert(p1), "First insertion should succeed");
        assertTrue(!bst.insert(pDuplicate), "Duplicate patient ID insertion should return false");
        assertEquals(1, bst.getSize(), "BST size should remain 1");
    }

    private static void testDeletionLeafNode() {
        BinarySearchTree bst = new BinarySearchTree();
        Patient p1 = new Patient(102, "Root Patient", 50, "555-0001", "Fever", "Standard");
        Patient p2 = new Patient(101, "Leaf Patient", 30, "555-0002", "Headache", "Standard");

        bst.insert(p1);
        bst.insert(p2);

        assertTrue(bst.delete(101), "Should successfully delete leaf node 101");
        assertTrue(bst.search(101) == null, "Patient 101 should no longer be found");
        assertEquals(1, bst.getSize(), "BST size should decrease to 1");
    }

    private static void testDeletionOneChildNode() {
        BinarySearchTree bst = new BinarySearchTree();
        Patient p1 = new Patient(105, "Node 105", 50, "555-0001", "Fever", "Standard");
        Patient p2 = new Patient(102, "Node 102", 30, "555-0002", "Headache", "Standard");
        Patient p3 = new Patient(101, "Node 101", 20, "555-0003", "Flu", "Standard");

        bst.insert(p1);
        bst.insert(p2);
        bst.insert(p3); // 102 has only left child (101)

        assertTrue(bst.delete(102), "Should delete node 102 with one child");
        assertTrue(bst.search(102) == null, "Node 102 should be deleted");
        assertTrue(bst.search(101) != null, "Child node 101 should still exist in tree");
        assertEquals(2, bst.getSize(), "BST size should be 2");
    }

    private static void testDeletionTwoChildrenNode() {
        BinarySearchTree bst = new BinarySearchTree();
        Patient p1 = new Patient(102, "Root 102", 50, "555-0001", "Fever", "Standard");
        Patient p2 = new Patient(101, "Left 101", 30, "555-0002", "Headache", "Standard");
        Patient p3 = new Patient(105, "Right 105", 40, "555-0003", "Flu", "Standard");

        bst.insert(p1);
        bst.insert(p2);
        bst.insert(p3);

        assertTrue(bst.delete(102), "Should delete root node 102 with two children");
        assertTrue(bst.search(102) == null, "Node 102 should be deleted");
        assertEquals(2, bst.getSize(), "BST size should be 2");
        assertTrue(bst.search(101) != null, "Child 101 should remain");
        assertTrue(bst.search(105) != null, "Child 105 should remain");
    }

    private static void testInOrderTraversal() {
        BinarySearchTree bst = new BinarySearchTree();
        bst.insert(new Patient(104, "Patient 104", 40, "555-0104", "Condition", "Standard"));
        bst.insert(new Patient(101, "Patient 101", 20, "555-0101", "Condition", "Standard"));
        bst.insert(new Patient(103, "Patient 103", 30, "555-0103", "Condition", "Standard"));
        bst.insert(new Patient(102, "Patient 102", 25, "555-0102", "Condition", "Standard"));

        List<Patient> list = bst.getInOrderList();
        assertEquals(4, list.size(), "In-order list size should match");
        assertEquals(101, list.get(0).getPatientId(), "1st element should be 101");
        assertEquals(102, list.get(1).getPatientId(), "2nd element should be 102");
        assertEquals(103, list.get(2).getPatientId(), "3rd element should be 103");
        assertEquals(104, list.get(3).getPatientId(), "4th element should be 104");
    }

    private static void testJSONRepresentation() {
        BinarySearchTree bst = new BinarySearchTree();
        Patient p1 = new Patient(101, "Alice", 30, "555-0001", "Fever", "Standard");
        bst.insert(p1);

        String json = bst.treeToJSON();
        assertTrue(json.contains("\"patientId\":101"), "JSON tree representation should contain patient ID");
        assertTrue(json.contains("\"patientName\":\"Alice\""), "JSON tree representation should contain patient name");
    }

    private static void testNullAndEmptyCases() {
        BinarySearchTree bst = new BinarySearchTree();
        assertTrue(bst.isEmpty(), "New BST should be empty");
        assertTrue(!bst.insert(null), "Inserting null should return false");
        assertTrue(bst.search(101) == null, "Searching empty BST should return null");
        assertTrue(!bst.delete(101), "Deleting from empty BST should return false");
    }
}
