package com.igap.collegeevents.Adapter;

public class Register {

    private String docId;       // 🔹 Firestore document ID
    private String eventID;
    private String eventTitle;
    private String status;
    private String userEmail;

    public Register() {

    }

    public Register(String docId, String eventID, String eventTitle, String status, String userEmail) {
        this.docId = docId;
        this.eventID = eventID;
        this.eventTitle = eventTitle;
        this.status = status;
        this.userEmail = userEmail;
    }
    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }

    public String getEventID() { return eventID; }
    public void setEventID(String eventID) { this.eventID = eventID; }

    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
}
