package service;

import datastructures.BinarySearchTree;
import datastructures.EmergencyQueue;
import datastructures.TreatmentStack;
import model.Patient;
import model.TreatmentRecord;
import model.VisitRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HospitalManager {
    private BinarySearchTree patientBST;
    private EmergencyQueue emergencyQueue;
    private TreatmentStack treatmentStack;
    private List<String> executionLogs;
    private int treatmentCounter = 500;

    public HospitalManager() {
        this.patientBST = new BinarySearchTree();
        this.emergencyQueue = new EmergencyQueue();
        this.treatmentStack = new TreatmentStack();
        this.executionLogs = new ArrayList<>();
        preloadSampleData();
    }

    private void log(String action) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String entry = "[" + timestamp + "] " + action;
        executionLogs.add(0, entry); // latest logs first
        if (executionLogs.size() > 100) executionLogs.remove(executionLogs.size() - 1);
        System.out.println(entry);
    }

    private void preloadSampleData() {
        log("System Initializing: Loading Ampara Hospital Emergency records...");

        // Create Sri Lankan sample patients (Using requested names: Sithum, Kumara, Luthfi, Jaya, Musharraf, Hanoof)
        Patient p105 = new Patient(105, "Sithum Perera", 42, "+94 77 123 4567", "Hypertensive Crisis", "Critical");
        Patient p102 = new Patient(102, "Kumara Silva", 29, "+94 71 987 6543", "Acute Appendicitis", "Urgent");
        Patient p108 = new Patient(108, "Luthfi Hassan", 35, "+94 76 555 4321", "Severe Asthma Attack", "Critical");
        Patient p101 = new Patient(101, "Jaya Wickramasinghe", 61, "+94 70 333 2211", "Minor Fractured Wrist", "Standard");
        Patient p104 = new Patient(104, "Musharraf Ahmed", 24, "+94 75 888 9900", "Dengue High Fever", "Standard");
        Patient p110 = new Patient(110, "Hanoof", 50, "+94 77 444 7788", "Chest Pain / Angina", "Critical");

        // Add visit histories (Singly Linked List) using Sri Lankan doctors
        p105.getVisitHistory().addVisit(new VisitRecord("V-201", "2026-07-15", "Dr. Hanoof", "Essential Hypertension", "Prescribed Lisinopril 10mg"));
        p105.getVisitHistory().addVisit(new VisitRecord("V-202", "2026-08-02", "Dr. Jaya Jayawardena", "Routine BP Check", "Adjusted Dosage to 20mg"));

        p102.getVisitHistory().addVisit(new VisitRecord("V-105", "2026-06-10", "Dr. Sithum Fernando", "Abdominal Discomfort", "Ultrasound scan ordered"));

        p108.getVisitHistory().addVisit(new VisitRecord("V-301", "2026-04-12", "Dr. Musharraf Ahmed", "Seasonal Asthma", "Salbutamol Inhaler Refill"));
        p108.getVisitHistory().addVisit(new VisitRecord("V-302", "2026-05-20", "Dr. Luthfi Hassan", "Bronchial Spasm", "Nebulizer Therapy at OPD"));
        p108.getVisitHistory().addVisit(new VisitRecord("V-303", "2026-08-11", "Dr. Hanoof", "Follow-up", "Steroid course completed"));

        p101.getVisitHistory().addVisit(new VisitRecord("V-090", "2026-01-05", "Dr. Kumara Silva", "Annual Medical Checkup", "All vital metrics stable"));

        // Insert patients into BST (Patient Records)
        patientBST.insert(p105);
        patientBST.insert(p102);
        patientBST.insert(p108);
        patientBST.insert(p101);
        patientBST.insert(p104);
        patientBST.insert(p110);

        log("BST: Inserted 6 patient records into Ampara Hospital BST. Root ID = 105.");

        // Enqueue into Emergency Queue (FIFO)
        emergencyQueue.enqueue(p105);
        emergencyQueue.enqueue(p108);
        emergencyQueue.enqueue(p102);
        emergencyQueue.enqueue(p110);

        log("Queue (FIFO): Enqueued 4 emergency patients into Ampara ER Waiting Line.");

        // Preload completed treatments into Treatment Stack (LIFO)
        TreatmentRecord tr1 = new TreatmentRecord("TRT-498", 101, "Jaya Wickramasinghe", "Dr. Kumara Silva", "Applied splint and cast for wrist fracture. X-Ray verified.", "2026-08-27 18:30", "Standard");
        TreatmentRecord tr2 = new TreatmentRecord("TRT-499", 104, "Musharraf Ahmed", "Dr. Sithum Fernando", "Administered IV fluids and Paracetamol for Dengue fever.", "2026-08-27 19:45", "Standard");

        treatmentStack.push(tr1);
        treatmentStack.push(tr2);

        log("Stack (LIFO): Pushed 2 completed treatment records onto Ampara Treatment Stack.");
    }

    // BST Operations
    public synchronized boolean insertPatient(Patient patient) {
        boolean success = patientBST.insert(patient);
        if (success) {
            log("BST Operations -> Inserted Patient ID #" + patient.getPatientId() + " (" + patient.getPatientName() + ")");
        } else {
            log("BST Operations ERROR -> Patient ID #" + patient.getPatientId() + " already exists!");
        }
        return success;
    }

    public synchronized Patient searchPatient(int patientId) {
        Patient patient = patientBST.search(patientId);
        if (patient != null) {
            log("BST Operations -> Found Patient ID #" + patientId + " (" + patient.getPatientName() + ")");
        } else {
            log("BST Operations -> Patient ID #" + patientId + " not found in BST.");
        }
        return patient;
    }

    public synchronized boolean deletePatient(int patientId) {
        boolean success = patientBST.delete(patientId);
        if (success) {
            log("BST Operations -> Deleted Patient ID #" + patientId + " from BST.");
        } else {
            log("BST Operations ERROR -> Failed to delete Patient ID #" + patientId + " (not found).");
        }
        return success;
    }

    public synchronized BinarySearchTree getPatientBST() {
        return patientBST;
    }

    // Queue Operations
    public synchronized boolean enqueueEmergency(int patientId) {
        Patient patient = patientBST.search(patientId);
        if (patient == null) {
            log("Queue ERROR -> Patient ID #" + patientId + " not found in BST. Cannot enqueue.");
            return false;
        }
        emergencyQueue.enqueue(patient);
        log("Queue (FIFO) Enqueue -> Patient #" + patientId + " (" + patient.getPatientName() + ") added to ER Queue.");
        return true;
    }

    public synchronized TreatmentRecord dequeueAndTreat(String doctorName, String treatmentDetails) {
        if (emergencyQueue.isEmpty()) {
            log("Queue WARNING -> Attempted dequeue but Emergency Queue is EMPTY!");
            return null;
        }
        Patient patient = emergencyQueue.dequeue();
        treatmentCounter++;
        String trtId = "TRT-" + treatmentCounter;
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        TreatmentRecord record = new TreatmentRecord(
            trtId,
            patient.getPatientId(),
            patient.getPatientName(),
            (doctorName != null && !doctorName.isEmpty()) ? doctorName : "Dr. Hanoof",
            (treatmentDetails != null && !treatmentDetails.isEmpty()) ? treatmentDetails : "Emergency Stabilization & IV Fluids",
            timeStr,
            patient.getTriageLevel()
        );

        // Push to Treatment Stack (LIFO)
        treatmentStack.push(record);
        log("Queue Dequeue & Stack Push -> Dequeued Patient #" + patient.getPatientId() + " (" + patient.getPatientName() + "). Completed treatment record " + trtId + " PUSHED to Stack.");

        // Automatically record this treatment in Patient's Visit History (Singly Linked List)
        String visitId = "V-" + (100 + (int)(Math.random() * 900));
        VisitRecord visit = new VisitRecord(
            visitId,
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            record.getDoctorName(),
            patient.getMedicalCondition(),
            record.getTreatmentDetails()
        );
        patient.getVisitHistory().addVisit(visit);
        log("Linked List Visit History -> Added Visit " + visitId + " to Patient #" + patient.getPatientId() + "'s Singly Linked List.");

        return record;
    }

    public synchronized EmergencyQueue getEmergencyQueue() {
        return emergencyQueue;
    }

    // Stack Operations
    public synchronized TreatmentRecord popTreatmentStack() {
        if (treatmentStack.isEmpty()) {
            log("Stack WARNING -> Attempted pop but Treatment Stack is EMPTY!");
            return null;
        }
        TreatmentRecord record = treatmentStack.pop();
        log("Stack (LIFO) POP -> Popped most recent treatment record " + record.getTreatmentId() + " (Patient: " + record.getPatientName() + ").");
        return record;
    }

    public synchronized TreatmentStack getTreatmentStack() {
        return treatmentStack;
    }

    // Singly Linked List Visit Operations
    public synchronized boolean addPatientVisit(int patientId, String visitDate, String doctorName, String diagnosis, String treatment) {
        Patient patient = patientBST.search(patientId);
        if (patient == null) {
            log("Linked List ERROR -> Patient ID #" + patientId + " not found.");
            return false;
        }
        String visitId = "V-" + (100 + (int)(Math.random() * 900));
        VisitRecord visit = new VisitRecord(visitId, visitDate, doctorName, diagnosis, treatment);
        patient.getVisitHistory().addVisit(visit);
        log("Linked List -> Added visit " + visitId + " to Patient #" + patientId + "'s history.");
        return true;
    }

    public synchronized boolean removePatientVisit(int patientId, String visitId) {
        Patient patient = patientBST.search(patientId);
        if (patient == null) return false;
        boolean removed = patient.getVisitHistory().removeVisit(visitId);
        if (removed) {
            log("Linked List -> Removed visit " + visitId + " from Patient #" + patientId + "'s history.");
        } else {
            log("Linked List -> Visit ID " + visitId + " not found in Patient #" + patientId + "'s history.");
        }
        return removed;
    }

    public synchronized List<String> getExecutionLogs() {
        return executionLogs;
    }
}
