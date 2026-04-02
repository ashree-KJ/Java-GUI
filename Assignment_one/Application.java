package Assignment_one;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Assignment_one.Application class representing volunteer applications for trips
 * @author Aaditya kumar Jaiswal
 * @studentID e2300549
 */
public class Application implements Serializable {
    private static final long serialVersionUID = 6L;

    private static int nextApplicationID = 2001;
    private int applicationID;
    private LocalDate applicationDate;
    private String status;
    private String remarks;
    private Volunteer volunteer;
    private Trip trip;

    /**
     * Constructor for Assignment_one.Application
     * @param volunteer the volunteer applying
     * @param trip the trip being applied for
     */
    public Application(Volunteer volunteer, Trip trip) {
        this.applicationID = nextApplicationID++;
        this.applicationDate = LocalDate.now();
        this.status = "NEW";
        this.remarks = "";
        this.volunteer = volunteer;
        this.trip = trip;
    }

    /** @return application ID */
    public int getApplicationID() { return applicationID; }

    /** @return application date */
    public LocalDate getApplicationDate() { return applicationDate; }

    /** @param applicationDate the application date */
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }

    /** @return status */
    public String getStatus() { return status; }

    /**
     * Set status
     * @param status the status (NEW, ACCEPTED, REJECTED)
     */
    public void setStatus(String status) { this.status = status; }

    /** @return remarks */
    public String getRemarks() { return remarks; }

    /** @param remarks the remarks */
    public void setRemarks(String remarks) { this.remarks = remarks; }

    /** @return the volunteer */
    public Volunteer getVolunteer() { return volunteer; }

    /** @param volunteer the volunteer */
    public void setVolunteer(Volunteer volunteer) { this.volunteer = volunteer; }

    /** @return the trip */
    public Trip getTrip() { return trip; }

    /** @param trip the trip */
    public void setTrip(Trip trip) { this.trip = trip; }

    /**
     * Set the next application ID counter (used when loading from file)
     * @param id the next ID to use
     */
    public static void setNextApplicationID(int id) { nextApplicationID = id; }

    /** @return next application ID value */
    public static int getNextApplicationID() { return nextApplicationID; }

    @Override
    public String toString() {
        return "App ID: " + applicationID + " | Date: " + applicationDate +
                " | Status: " + status + " | Assignment_one.Trip: " + trip.getTripID();
    }
}
