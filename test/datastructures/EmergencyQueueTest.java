package test.datastructures;

import datastructures.EmergencyQueue;
import model.Patient;
import java.util.List;

public class EmergencyQueueTest {

    public static void runTests() {
        System.out.println("Running EmergencyQueue (FIFO) Tests...");
        testEnqueueAndDequeueFIFO();
        testPeek();
        testQueueSizeAndIsEmpty();
        testNullEnqueue();
        testEmptyDequeueAndPeek();
        testToListAndJSON();
        System.out.println("  [OK] EmergencyQueue tests passed.\n");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("EmergencyQueue Test Failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError("EmergencyQueue Test Failed: " + message + " | Expected: " + expected + ", Actual: " + actual);
    }

    private static void testEnqueueAndDequeueFIFO() {
        EmergencyQueue queue = new EmergencyQueue();
        Patient p1 = new Patient(101, "Patient One", 40, "555-0101", "Cardiac Arrest", "Critical");
        Patient p2 = new Patient(102, "Patient Two", 25, "555-0102", "Severe Cut", "Urgent");
        Patient p3 = new Patient(103, "Patient Three", 60, "555-0103", "Mild Rash", "Standard");

        queue.enqueue(p1);
        queue.enqueue(p2);
        queue.enqueue(p3);

        assertEquals(3, queue.getSize(), "Queue size should be 3");

        // FIFO verification
        Patient dequeued1 = queue.dequeue();
        assertEquals(101, dequeued1.getPatientId(), "First dequeued should be Patient One (101)");

        Patient dequeued2 = queue.dequeue();
        assertEquals(102, dequeued2.getPatientId(), "Second dequeued should be Patient Two (102)");

        Patient dequeued3 = queue.dequeue();
        assertEquals(103, dequeued3.getPatientId(), "Third dequeued should be Patient Three (103)");

        assertTrue(queue.isEmpty(), "Queue should be empty after dequeuing all patients");
    }

    private static void testPeek() {
        EmergencyQueue queue = new EmergencyQueue();
        Patient p1 = new Patient(101, "Front Patient", 35, "555-0101", "Trauma", "Critical");
        Patient p2 = new Patient(102, "Next Patient", 45, "555-0102", "Fever", "Standard");

        queue.enqueue(p1);
        queue.enqueue(p2);

        Patient peeked = queue.peek();
        assertEquals(101, peeked.getPatientId(), "Peek should return the front patient (101)");
        assertEquals(2, queue.getSize(), "Peek should not remove the patient from queue");
    }

    private static void testQueueSizeAndIsEmpty() {
        EmergencyQueue queue = new EmergencyQueue();
        assertTrue(queue.isEmpty(), "New queue should be empty");
        assertEquals(0, queue.getSize(), "New queue size should be 0");

        Patient p1 = new Patient(101, "Test Patient", 30, "555-0101", "Asthma", "Urgent");
        queue.enqueue(p1);

        assertTrue(!queue.isEmpty(), "Queue should not be empty after enqueue");
        assertEquals(1, queue.getSize(), "Queue size should be 1");

        queue.dequeue();
        assertTrue(queue.isEmpty(), "Queue should be empty after dequeue");
        assertEquals(0, queue.getSize(), "Queue size should be 0");
    }

    private static void testNullEnqueue() {
        EmergencyQueue queue = new EmergencyQueue();
        queue.enqueue(null);
        assertEquals(0, queue.getSize(), "Enqueueing null should not increase queue size");
        assertTrue(queue.isEmpty(), "Queue should remain empty");
    }

    private static void testEmptyDequeueAndPeek() {
        EmergencyQueue queue = new EmergencyQueue();
        assertTrue(queue.dequeue() == null, "Dequeueing empty queue should return null");
        assertTrue(queue.peek() == null, "Peeking empty queue should return null");
    }

    private static void testToListAndJSON() {
        EmergencyQueue queue = new EmergencyQueue();
        Patient p1 = new Patient(101, "Patient A", 30, "555-0101", "Condition A", "Urgent");
        Patient p2 = new Patient(102, "Patient B", 40, "555-0102", "Condition B", "Standard");

        queue.enqueue(p1);
        queue.enqueue(p2);

        List<Patient> list = queue.toList();
        assertEquals(2, list.size(), "List size should match queue size");
        assertEquals("Patient A", list.get(0).getPatientName(), "First element should be Patient A");

        String json = queue.toJSON();
        assertTrue(json.startsWith("[") && json.endsWith("]"), "JSON should be a valid JSON array format");
        assertTrue(json.contains("\"patientId\":101"), "JSON should contain Patient A ID");
        assertTrue(json.contains("\"patientId\":102"), "JSON should contain Patient B ID");
    }
}
