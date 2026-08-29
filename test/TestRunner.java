package test;

import test.datastructures.BinarySearchTreeTest;
import test.datastructures.EmergencyQueueTest;
import test.datastructures.TreatmentStackTest;
import test.datastructures.SinglyLinkedListTest;

public class TestRunner {

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   MINI HOSPITAL EMS - DATA STRUCTURES AUTOMATED TEST SUITE       ");
        System.out.println("==================================================================");
        System.out.println();

        int passedSuites = 0;
        int failedSuites = 0;

        // Suite 1: Binary Search Tree
        try {
            BinarySearchTreeTest.runTests();
            passedSuites++;
        } catch (Throwable t) {
            failedSuites++;
            System.err.println("  [FAIL] BinarySearchTree tests failed: " + t.getMessage());
            t.printStackTrace();
        }

        // Suite 2: Treatment Stack
        try {
            TreatmentStackTest.runTests();
            passedSuites++;
        } catch (Throwable t) {
            failedSuites++;
            System.err.println("  [FAIL] TreatmentStack tests failed: " + t.getMessage());
            t.printStackTrace();
        }

        // Suite 3: Emergency Queue
        try {
            EmergencyQueueTest.runTests();
            passedSuites++;
        } catch (Throwable t) {
            failedSuites++;
            System.err.println("  [FAIL] EmergencyQueue tests failed: " + t.getMessage());
            t.printStackTrace();
        }

        // Suite 4: Singly Linked List
        try {
            SinglyLinkedListTest.runTests();
            passedSuites++;
        } catch (Throwable t) {
            failedSuites++;
            System.err.println("  [FAIL] SinglyLinkedList tests failed: " + t.getMessage());
            t.printStackTrace();
        }

        System.out.println("==================================================================");
        System.out.println(String.format("TEST RESULTS SUMMARY: Passed Suites: %d | Failed Suites: %d", passedSuites, failedSuites));
        System.out.println("==================================================================");

        if (failedSuites > 0) {
            System.exit(1);
        } else {
            System.exit(0);
        }
    }
}
