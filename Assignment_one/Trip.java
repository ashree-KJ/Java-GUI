package Assignment_one;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Assignment_one.Trip class representing relief trips organized by Assignment_one.CRS
 * @author Aaditya kumar Jaiswal
 * @studentID e2300549
 */
public class Trip implements Serializable {
    private static final long serialVersionUID = 5L;

    private static int nextTripID = 1001;
    private int tripID;
    private LocalDate tripDate;
    private String destination;
    private String description;
    private String crisisType;
    private int volunteersRequired;
    private Staff organizer;
    private ArrayList<Application> applications;

    /**
     * Constructor for Assignment_one.Trip
     * @param tripDate the trip date
     * @param destination the destination
     * @param description the description
     * @param crisisType the crisis type (FLOOD, EARTHQUAKE, WILDFIRE)
     * @param volunteersRequired the number of volunteers required
     * @param organizer the staff organizing the trip
     */
    public Trip(LocalDate tripDate, String destination, String description,
                String crisisType, int volunteersRequired, Staff organizer) {
        this.tripID = nextTripID++;
        this.tripDate = tripDate;
        this.destination = destination;
        this.description = description;
        this.crisisType = crisisType;
        this.volunteersRequired = volunteersRequired;
        this.organizer = organizer;
        this.applications = new ArrayList<>();
    }

    /** @return trip ID */
    public int getTripID() { return tripID; }

    /** @return trip date */
    public LocalDate getTripDate() { return tripDate; }

    /** @param tripDate the trip date */
    public void setTripDate(LocalDate tripDate) { this.tripDate = tripDate; }

    /** @return destination */
    public String getDestination() { return destination; }

    /** @param destination the destination */
    public void setDestination(String destination) { this.destination = destination; }

    /** @return description */
    public String getDescription() { return description; }

    /** @param description the description */
    public void setDescription(String description) { this.description = description; }

    /** @return crisis type */
    public String getCrisisType() { return crisisType; }

    /** @param crisisType the crisis type */
    public void setCrisisType(String crisisType) { this.crisisType = crisisType; }

    /** @return number of volunteers required */
    public int getVolunteersRequired() { return volunteersRequired; }

    /** @param volunteersRequired the number of volunteers required */
    public void setVolunteersRequired(int volunteersRequired) { this.volunteersRequired = volunteersRequired; }

    /** @return the staff organizing the trip */
    public Staff getOrganizer() { return organizer; }

    /** @param organizer the staff organizing the trip */
    public void setOrganizer(Staff organizer) { this.organizer = organizer; }

    /** @return list of applications */
    public ArrayList<Application> getApplications() { return applications; }

    /**
     * Add an application
     * @param application the application to add
     */
    public void addApplication(Application application) { applications.add(application); }

    /**
     * Check if space is available
     * @return true if space available
     */
    public boolean isSpaceAvailable() {
        return getAcceptedCount() < volunteersRequired;
    }

    /**
     * Get accepted applications count
     * @return number of accepted applications
     */
    public int getAcceptedCount() {
        int count = 0;
        for (Application app : applications) {
            if (app.getStatus().equals("ACCEPTED")) count++;
        }
        return count;
    }

    /**
     * Set the next trip ID counter (used when loading from file)
     * @param id the next ID to use
     */
    public static void setNextTripID(int id) { nextTripID = id; }

    /** @return next trip ID value */
    public static int getNextTripID() { return nextTripID; }

    @Override
    public String toString() {
        return "Assignment_one.Trip ID: " + tripID + " | " + destination + " | " + crisisType +
                " | " + tripDate + " | Volunteers: " + getAcceptedCount() + "/" + volunteersRequired;
    }
}
