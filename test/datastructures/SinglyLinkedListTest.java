package test.datastructures;

import datastructures.SinglyLinkedList;
import model.VisitRecord;

public class SinglyLinkedListTest {

    public static void runTests() {
        System.out.println("Running SinglyLinkedList Tests...");
        testAddVisit();
        testSearchVisit();
        testRemoveVisitHead();
        testRemoveVisitMiddleAndTail();
        testRemoveVisitNonExistent();
        testIsEmptyAndSize();
        testToJSON();
        System.out.println("  [OK] SinglyLinkedList tests passed.\n");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("SinglyLinkedList Test Failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError("SinglyLinkedList Test Failed: " + message + " | Expected: " + expected + ", Actual: " + actual);
    }

    private static void testAddVisit() {
        SinglyLinkedList list = new SinglyLinkedList();
        VisitRecord v1 = new VisitRecord("VIS-001", "2026-08-01", "Dr. Adams", "Hypertension", "Prescribed Amlodipine");
        VisitRecord v2 = new VisitRecord("VIS-002", "2026-08-15", "Dr. Baker", "Routine Checkup", "Blood Test");

        list.addVisit(v1);
        list.addVisit(v2);

        assertEquals(2, list.getSize(), "List size should be 2");
        // Most recent visit added to head
        assertEquals("VIS-002", list.getHead().getData().getVisitId(), "Head of linked list should be VIS-002");
    }

    private static void testSearchVisit() {
        SinglyLinkedList list = new SinglyLinkedList();
        VisitRecord v1 = new VisitRecord("VIS-001", "2026-08-01", "Dr. Adams", "Hypertension", "Prescribed Amlodipine");
        VisitRecord v2 = new VisitRecord("VIS-002", "2026-08-15", "Dr. Baker", "Routine Checkup", "Blood Test");

        list.addVisit(v1);
        list.addVisit(v2);

        VisitRecord found = list.searchVisit("VIS-001");
        assertTrue(found != null, "VIS-001 should be found");
        assertEquals("Dr. Adams", found.getDoctorName(), "Doctor name should match");

        // Case insensitive check
        VisitRecord foundCaseInsensitive = list.searchVisit("vis-002");
        assertTrue(foundCaseInsensitive != null, "Search should be case insensitive");

        VisitRecord notFound = list.searchVisit("VIS-999");
        assertTrue(notFound == null, "Non-existent visit ID should return null");
    }

    private static void testRemoveVisitHead() {
        SinglyLinkedList list = new SinglyLinkedList();
        VisitRecord v1 = new VisitRecord("VIS-001", "2026-08-01", "Dr. Adams", "Diagnosis 1", "Treatment 1");
        VisitRecord v2 = new VisitRecord("VIS-002", "2026-08-15", "Dr. Baker", "Diagnosis 2", "Treatment 2");

        list.addVisit(v1);
        list.addVisit(v2); // v2 is head

        assertTrue(list.removeVisit("VIS-002"), "Removing head visit VIS-002 should succeed");
        assertEquals(1, list.getSize(), "Size should decrease to 1");
        assertEquals("VIS-001", list.getHead().getData().getVisitId(), "Head should now be VIS-001");
    }

    private static void testRemoveVisitMiddleAndTail() {
        SinglyLinkedList list = new SinglyLinkedList();
        VisitRecord v1 = new VisitRecord("VIS-001", "2026-08-01", "Dr. A", "Diag 1", "Trt 1");
        VisitRecord v2 = new VisitRecord("VIS-002", "2026-08-10", "Dr. B", "Diag 2", "Trt 2");
        VisitRecord v3 = new VisitRecord("VIS-003", "2026-08-20", "Dr. C", "Diag 3", "Trt 3");

        list.addVisit(v1); // tail
        list.addVisit(v2); // middle
        list.addVisit(v3); // head

        assertTrue(list.removeVisit("VIS-002"), "Removing middle visit VIS-002 should succeed");
        assertEquals(2, list.getSize(), "Size should be 2");
        assertTrue(list.searchVisit("VIS-002") == null, "VIS-002 should be removed");

        assertTrue(list.removeVisit("VIS-001"), "Removing tail visit VIS-001 should succeed");
        assertEquals(1, list.getSize(), "Size should be 1");
        assertTrue(list.searchVisit("VIS-001") == null, "VIS-001 should be removed");
    }

    private static void testRemoveVisitNonExistent() {
        SinglyLinkedList list = new SinglyLinkedList();
        VisitRecord v1 = new VisitRecord("VIS-001", "2026-08-01", "Dr. A", "Diag 1", "Trt 1");
        list.addVisit(v1);

        assertTrue(!list.removeVisit("VIS-999"), "Removing non-existent visit should return false");
        assertEquals(1, list.getSize(), "Size should remain unchanged");
    }

    private static void testIsEmptyAndSize() {
        SinglyLinkedList list = new SinglyLinkedList();
        assertTrue(list.isEmpty(), "New list should be empty");
        assertEquals(0, list.getSize(), "New list size should be 0");

        list.addVisit(new VisitRecord("VIS-001", "2026-08-01", "Dr. A", "Diag 1", "Trt 1"));
        assertTrue(!list.isEmpty(), "List should not be empty after adding visit");
        assertEquals(1, list.getSize(), "List size should be 1");
    }

    private static void testToJSON() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addVisit(new VisitRecord("VIS-001", "2026-08-01", "Dr. Adams", "Hypertension", "Amlodipine"));

        String json = list.toJSON();
        assertTrue(json.startsWith("[") && json.endsWith("]"), "JSON output should be a JSON array");
        assertTrue(json.contains("\"visitId\":\"VIS-001\""), "JSON should contain visit ID");
        assertTrue(json.contains("\"doctorName\":\"Dr. Adams\""), "JSON should contain doctor name");
    }
}
