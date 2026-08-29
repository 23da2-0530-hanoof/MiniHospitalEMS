package model;

import datastructures.SinglyLinkedList;

public class Patient {
    private int patientId;
    private String patientName;
    private int age;
    private String contactNumber;
    private String medicalCondition;
    private String triageLevel; // "Critical", "Urgent", "Standard"
    private SinglyLinkedList visitHistory;

    public Patient(int patientId, String patientName, int age, String contactNumber, String medicalCondition, String triageLevel) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.age = age;
        this.contactNumber = contactNumber;
        this.medicalCondition = medicalCondition;
        this.triageLevel = (triageLevel != null && !triageLevel.isEmpty()) ? triageLevel : "Standard";
        this.visitHistory = new SinglyLinkedList();
    }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getMedicalCondition() { return medicalCondition; }
    public void setMedicalCondition(String medicalCondition) { this.medicalCondition = medicalCondition; }

    public String getTriageLevel() { return triageLevel; }
    public void setTriageLevel(String triageLevel) { this.triageLevel = triageLevel; }

    public SinglyLinkedList getVisitHistory() { return visitHistory; }

    public String toJSON() {
        return String.format(
            "{\"patientId\":%d,\"patientName\":\"%s\",\"age\":%d,\"contactNumber\":\"%s\",\"medicalCondition\":\"%s\",\"triageLevel\":\"%s\",\"visitHistory\":%s}",
            patientId, escape(patientName), age, escape(contactNumber), escape(medicalCondition), escape(triageLevel), visitHistory.toJSON()
        );
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
