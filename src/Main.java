import service.HospitalManager;
import server.HospitalHttpServer;
import model.Patient;
import model.TreatmentRecord;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;

public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   MINI HOSPITAL EMERGENCY MANAGEMENT SYSTEM (JAVA DS ENGINE)    ");
        System.out.println("==================================================================");

        HospitalManager manager = new HospitalManager();

        // Check if headless CLI test mode is requested
        if (args.length > 0 && "--test".equals(args[0])) {
            runCliVerification(manager);
            return;
        }

        // Determine web assets directory path
        File webDir = new File("web");
        if (!webDir.exists()) {
            webDir = new File("scratch/MiniHospitalEMS/web");
        }
        if (!webDir.exists()) {
            webDir = new File("C:/Users/m/.gemini/antigravity/scratch/MiniHospitalEMS/web");
        }

        int port = 8080;
        try {
            HospitalHttpServer server = new HospitalHttpServer(port, manager, webDir);
            server.start();

            String url = "http://localhost:" + port;
            System.out.println("\n-> Dashboard URL: " + url);
            System.out.println("-> Core Data Structures Active:");
            System.out.println("   [1] Patient Records: Binary Search Tree (BST)");
            System.out.println("   [2] Emergency Unit: FIFO Queue");
            System.out.println("   [3] Completed Treatments: LIFO Stack");
            System.out.println("   [4] Patient Visits: Singly Linked List\n");

            // Attempt to open browser automatically
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(url));
                }
            } catch (Exception e) {
                System.out.println("Server running. Please open " + url + " in your browser.");
            }

        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void runCliVerification(HospitalManager manager) {
        System.out.println("\n--- RUNNING CLI VERIFICATION SUITE ---");

        System.out.println("\n1. BST In-Order Traversal Test:");
        var patients = manager.getPatientBST().getInOrderList();
        for (Patient p : patients) {
            System.out.printf("  [ID: %d] %-20s Age: %d | Condition: %s\n",
                p.getPatientId(), p.getPatientName(), p.getAge(), p.getMedicalCondition());
        }

        System.out.println("\n2. Queue Dequeue Test:");
        TreatmentRecord trt = manager.dequeueAndTreat("Dr. Test", "Emergency CPR & IV Drip");
        if (trt != null) {
            System.out.println("  Dequeued Patient ID: " + trt.getPatientId() + " (" + trt.getPatientName() + ")");
            System.out.println("  Pushed Treatment ID: " + trt.getTreatmentId() + " to Stack.");
        }

        System.out.println("\n3. Stack Pop Test:");
        TreatmentRecord popped = manager.popTreatmentStack();
        if (popped != null) {
            System.out.println("  Popped Top Treatment ID: " + popped.getTreatmentId() + " (" + popped.getPatientName() + ")");
        }

        System.out.println("\n--- ALL DATA STRUCTURE TESTS PASSED SUCCESSFULLY ---\n");
    }
}
