package Assignment_one;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Assignment_one.Volunteer class representing volunteers in the Assignment_one.CRS system
 * @author Aaditya kumar jaiswal
 * @studentID e2300549
 */
public class Volunteer extends User implements Serializable {
    private static final long serialVersionUID = 3L;

    private ArrayList<Document> documents;
    private ArrayList<Application> applications;

    /**
     * Constructor for Assignment_one.Volunteer
     * @param username the username
     * @param password the password
     * @param fullName the full name
     * @param phone the phone number
     */
    public Volunteer(String username, String password, String fullName, String phone) {
        super(username, password, fullName, phone);
        this.documents = new ArrayList<>();
        this.applications = new ArrayList<>();
    }

    /** @return list of documents */
    public ArrayList<Document> getDocuments() { return documents; }

    /**
     * Add a document
     * @param document the document to add
     */
    public void addDocument(Document document) { documents.add(document); }

    /** @return list of applications */
    public ArrayList<Application> getApplications() { return applications; }

    /**
     * Apply for a trip
     * @param application the application
     */
    public void applyForTrip(Application application) { applications.add(application); }

    @Override
    public void viewTrips() { }

    /** View application status */
    public void viewApplicationStatus() { }

    @Override
    public String toString() {
        return super.toString() + ", Documents: " + documents.size() + ", Applications: " + applications.size();
    }
}
