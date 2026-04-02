package Assignment_one;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Assignment_one.Staff class representing Assignment_one.CRS staff members
 * @author Aaditya kumar Jaiswal
 * @studentID e2300549
 */
public class Staff extends User implements Serializable {
    private static final long serialVersionUID = 2L;

    private String position;
    private LocalDate dateJoined;
    private ArrayList<Trip> organizedTrips;

    /**
     * Constructor for Assignment_one.Staff
     * @param username the username
     * @param password the password
     * @param fullName the full name
     * @param phone the phone number
     * @param position the position
     * @param dateJoined the date joined
     */
    public Staff(String username, String password, String fullName, String phone,
                 String position, LocalDate dateJoined) {
        super(username, password, fullName, phone);
        this.position = position;
        this.dateJoined = dateJoined;
        this.organizedTrips = new ArrayList<>();
    }

    /** @return position */
    public String getPosition() { return position; }

    /** @param position the position */
    public void setPosition(String position) { this.position = position; }

    /** @return date joined */
    public LocalDate getDateJoined() { return dateJoined; }

    /** @param dateJoined the date joined */
    public void setDateJoined(LocalDate dateJoined) { this.dateJoined = dateJoined; }

    /** @return list of organized trips */
    public ArrayList<Trip> getOrganizedTrips() { return organizedTrips; }

    /**
     * Organize a new trip
     * @param trip the trip to organize
     */
    public void organizeTrip(Trip trip) { organizedTrips.add(trip); }

    @Override
    public void viewTrips() { }

    /**
     * Manage applications for a trip
     * @param trip the trip
     */
    public void manageApplications(Trip trip) { }

    @Override
    public String toString() {
        return super.toString() + ", Position: " + position + ", Date Joined: " + dateJoined;
    }
}
