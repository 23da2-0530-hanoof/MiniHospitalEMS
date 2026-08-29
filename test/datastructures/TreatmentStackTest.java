package test.datastructures;

import datastructures.TreatmentStack;
import model.TreatmentRecord;
import java.util.List;

public class TreatmentStackTest {

    public static void runTests() {
        System.out.println("Running TreatmentStack (LIFO) Tests...");
        testPushAndPopLIFO();
        testPeek();
        testStackSizeAndIsEmpty();
        testNullPush();
        testEmptyPopAndPeek();
        testToListAndJSON();
        System.out.println("  [OK] TreatmentStack tests passed.\n");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("TreatmentStack Test Failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError("TreatmentStack Test Failed: " + message + " | Expected: " + expected + ", Actual: " + actual);
    }

    private static void testPushAndPopLIFO() {
        TreatmentStack stack = new TreatmentStack();
        TreatmentRecord tr1 = new TreatmentRecord("TRT-1001", 101, "Alice", "Dr. Smith", "IV Drip", "2026-08-28 10:00", "Urgent");
        TreatmentRecord tr2 = new TreatmentRecord("TRT-1002", 102, "Bob", "Dr. Jones", "CPR & Oxygen", "2026-08-28 10:15", "Critical");
        TreatmentRecord tr3 = new TreatmentRecord("TRT-1003", 103, "Charlie", "Dr. Lee", "Bandage & Cleaning", "2026-08-28 10:30", "Standard");

        stack.push(tr1);
        stack.push(tr2);
        stack.push(tr3);

        assertEquals(3, stack.getSize(), "Stack size should be 3");

        // LIFO verification (Last In, First Out)
        TreatmentRecord popped1 = stack.pop();
        assertEquals("TRT-1003", popped1.getTreatmentId(), "First popped should be TRT-1003");

        TreatmentRecord popped2 = stack.pop();
        assertEquals("TRT-1002", popped2.getTreatmentId(), "Second popped should be TRT-1002");

        TreatmentRecord popped3 = stack.pop();
        assertEquals("TRT-1001", popped3.getTreatmentId(), "Third popped should be TRT-1001");

        assertTrue(stack.isEmpty(), "Stack should be empty after popping all elements");
    }

    private static void testPeek() {
        TreatmentStack stack = new TreatmentStack();
        TreatmentRecord tr1 = new TreatmentRecord("TRT-1001", 101, "Alice", "Dr. Smith", "IV Drip", "2026-08-28 10:00", "Urgent");
        TreatmentRecord tr2 = new TreatmentRecord("TRT-1002", 102, "Bob", "Dr. Jones", "CPR", "2026-08-28 10:15", "Critical");

        stack.push(tr1);
        stack.push(tr2);

        TreatmentRecord top = stack.peek();
        assertEquals("TRT-1002", top.getTreatmentId(), "Peek should return top record (TRT-1002)");
        assertEquals(2, stack.getSize(), "Peek should not modify stack size");
    }

    private static void testStackSizeAndIsEmpty() {
        TreatmentStack stack = new TreatmentStack();
        assertTrue(stack.isEmpty(), "New stack should be empty");
        assertEquals(0, stack.getSize(), "New stack size should be 0");

        TreatmentRecord tr1 = new TreatmentRecord("TRT-1001", 101, "Alice", "Dr. Smith", "IV Drip", "2026-08-28 10:00", "Urgent");
        stack.push(tr1);

        assertTrue(!stack.isEmpty(), "Stack should not be empty after push");
        assertEquals(1, stack.getSize(), "Stack size should be 1");

        stack.pop();
        assertTrue(stack.isEmpty(), "Stack should be empty after pop");
        assertEquals(0, stack.getSize(), "Stack size should be 0");
    }

    private static void testNullPush() {
        TreatmentStack stack = new TreatmentStack();
        stack.push(null);
        assertEquals(0, stack.getSize(), "Pushing null should not alter stack size");
        assertTrue(stack.isEmpty(), "Stack should remain empty");
    }

    private static void testEmptyPopAndPeek() {
        TreatmentStack stack = new TreatmentStack();
        assertTrue(stack.pop() == null, "Popping empty stack should return null");
        assertTrue(stack.peek() == null, "Peeking empty stack should return null");
    }

    private static void testToListAndJSON() {
        TreatmentStack stack = new TreatmentStack();
        TreatmentRecord tr1 = new TreatmentRecord("TRT-1001", 101, "Alice", "Dr. Smith", "IV Drip", "2026-08-28 10:00", "Urgent");
        TreatmentRecord tr2 = new TreatmentRecord("TRT-1002", 102, "Bob", "Dr. Jones", "CPR", "2026-08-28 10:15", "Critical");

        stack.push(tr1);
        stack.push(tr2);

        List<TreatmentRecord> list = stack.toList();
        assertEquals(2, list.size(), "List size should equal stack size");
        assertEquals("TRT-1002", list.get(0).getTreatmentId(), "Top element should be first in list");

        String json = stack.toJSON();
        assertTrue(json.startsWith("[") && json.endsWith("]"), "JSON output should be a JSON array");
        assertTrue(json.contains("\"treatmentId\":\"TRT-1001\""), "JSON should contain TRT-1001");
        assertTrue(json.contains("\"treatmentId\":\"TRT-1002\""), "JSON should contain TRT-1002");
    }
}
