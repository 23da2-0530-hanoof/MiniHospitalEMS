package model;

public class VisitRecord {
    private String visitId;
    private String visitDate;
    private String doctorName;
    private String diagnosis;
    private String treatment;

    public VisitRecord(String visitId, String visitDate, String doctorName, String diagnosis, String treatment) {
        this.visitId = visitId;
        this.visitDate = visitDate;
        this.doctorName = doctorName;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
    }

    public String getVisitId() { return visitId; }
    public void setVisitId(String visitId) { this.visitId = visitId; }

    public String getVisitDate() { return visitDate; }
    public void setVisitDate(String visitDate) { this.visitDate = visitDate; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String toJSON() {
        return String.format(
            "{\"visitId\":\"%s\",\"visitDate\":\"%s\",\"doctorName\":\"%s\",\"diagnosis\":\"%s\",\"treatment\":\"%s\"}",
            escape(visitId), escape(visitDate), escape(doctorName), escape(diagnosis), escape(treatment)
        );
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
