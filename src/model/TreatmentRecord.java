package model;

public class TreatmentRecord {
    private String treatmentId;
    private int patientId;
    private String patientName;
    private String doctorName;
    private String treatmentDetails;
    private String timestamp;
    private String triageLevel;

    public TreatmentRecord(String treatmentId, int patientId, String patientName, String doctorName, String treatmentDetails, String timestamp, String triageLevel) {
        this.treatmentId = treatmentId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.treatmentDetails = treatmentDetails;
        this.timestamp = timestamp;
        this.triageLevel = triageLevel;
    }

    public String getTreatmentId() { return treatmentId; }
    public int getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getDoctorName() { return doctorName; }
    public String getTreatmentDetails() { return treatmentDetails; }
    public String getTimestamp() { return timestamp; }
    public String getTriageLevel() { return triageLevel; }

    public String toJSON() {
        return String.format(
            "{\"treatmentId\":\"%s\",\"patientId\":%d,\"patientName\":\"%s\",\"doctorName\":\"%s\",\"treatmentDetails\":\"%s\",\"timestamp\":\"%s\",\"triageLevel\":\"%s\"}",
            escape(treatmentId), patientId, escape(patientName), escape(doctorName), escape(treatmentDetails), escape(timestamp), escape(triageLevel)
        );
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
