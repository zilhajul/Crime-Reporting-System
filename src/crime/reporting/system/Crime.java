package crime.reporting.system;

public class Crime {
    private int id, reportedBy;
    private String crimeType, location, description, suspectName;
    private String reporterName, reporterContact, status, reportDate;

    public Crime(int id, String crimeType, String location, String description,
                 String suspectName, String reporterName, String reporterContact,
                 int reportedBy, String status, String reportDate) {
        this.id = id; this.crimeType = crimeType; this.location = location;
        this.description = description; this.suspectName = suspectName;
        this.reporterName = reporterName; this.reporterContact = reporterContact;
        this.reportedBy = reportedBy; this.status = status; this.reportDate = reportDate;
    }

    public int getId()              { return id; }
    public String getCrimeType()    { return crimeType; }
    public String getLocation()     { return location; }
    public String getDescription()  { return description; }
    public String getSuspectName()  { return suspectName; }
    public String getReporterName() { return reporterName; }
    public String getReporterContact(){ return reporterContact; }
    public int getReportedBy()      { return reportedBy; }
    public String getStatus()       { return status; }
    public String getReportDate()   { return reportDate; }
    public void setStatus(String s) { this.status = s; }
}
