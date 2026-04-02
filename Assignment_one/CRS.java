package Assignment_one;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Assignment_one.CRS controller class managing the Crisis Relief Services system
 * @author Aaditya kumar Jaiswal
 * @studentID e2300549
 */
public class CRS implements Serializable {
    private static final long serialVersionUID = 7L;

    private ArrayList<User> users;
    private ArrayList<Trip> trips;

    /**
     * Constructor for Assignment_one.CRS - initialises collections and default manager
     */
    public CRS() {
        this.users = new ArrayList<>();
        this.trips = new ArrayList<>();
        initializeManager();
    }

    /**
     * Initialize default manager account
     */
    private void initializeManager() {
        Staff manager = new Staff("manager", "manager123", "System Manager", "0000000000",
                "Manager", LocalDate.of(2020, 1, 1));
        users.add(manager);
    }

    /**
     * Manager login - special validation for manager role
     * @param username the username
     * @param password the password
     * @return the manager if valid, null otherwise
     */
    public Staff managerLogin(String username, String password) {
        User user = login(username, password);
        if (user instanceof Staff) {
            Staff staff = (Staff) user;
            if (staff.getPosition().equalsIgnoreCase("Manager")) {
                return staff;
            }
        }
        return null;
    }

    /** @return list of users */
    public ArrayList<User> getUsers() { return users; }

    /** @return list of trips */
    public ArrayList<Trip> getTrips() { return trips; }

    /**
     * Add a user
     * @param user the user to add
     */
    public void addUser(User user) { users.add(user); }

    /**
     * Add a trip
     * @param trip the trip to add
     */
    public void addTrip(Trip trip) { trips.add(trip); }

    /**
     * Find user by username
     * @param username the username
     * @return the user or null if not found
     */
    public User findUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) return user;
        }
        return null;
    }

    /**
     * Check if username exists
     * @param username the username to check
     * @return true if username exists
     */
    public boolean usernameExists(String username) {
        return findUserByUsername(username) != null;
    }

    /**
     * Validate login
     * @param username the username
     * @param password the password
     * @return the user if valid, null otherwise
     */
    public User login(String username, String password) {
        User user = findUserByUsername(username);
        if (user != null && user.validateLogin(username, password)) return user;
        return null;
    }

    /**
     * Find trip by ID
     * @param tripID the trip ID
     * @return the trip or null if not found
     */
    public Trip findTripByID(int tripID) {
        for (Trip trip : trips) {
            if (trip.getTripID() == tripID) return trip;
        }
        return null;
    }

    /**
     * Get trips organized by a staff member
     * @param staff the staff member
     * @return list of trips
     */
    public ArrayList<Trip> getTripsByOrganizer(Staff staff) {
        ArrayList<Trip> staffTrips = new ArrayList<>();
        for (Trip trip : trips) {
            if (trip.getOrganizer().equals(staff)) staffTrips.add(trip);
        }
        return staffTrips;
    }

    /**
     * Get available trips for volunteers (future trips with space)
     * @return list of available trips
     */
    public ArrayList<Trip> getAvailableTrips() {
        ArrayList<Trip> availableTrips = new ArrayList<>();
        for (Trip trip : trips) {
            if (trip.isSpaceAvailable() && trip.getTripDate().isAfter(LocalDate.now())) {
                availableTrips.add(trip);
            }
        }
        return availableTrips;
    }

    /**
     * Check if volunteer has already applied for a trip
     * @param volunteer the volunteer
     * @param trip the trip
     * @return true if already applied
     */
    public boolean hasApplied(Volunteer volunteer, Trip trip) {
        for (Application app : volunteer.getApplications()) {
            if (app.getTrip().equals(trip)) return true;
        }
        return false;
    }

    /**
     * Check for conflicting trip dates
     * @param volunteer the volunteer
     * @param newTrip the new trip to check
     * @return true if there's a conflict
     */
    public boolean hasDateConflict(Volunteer volunteer, Trip newTrip) {
        for (Application app : volunteer.getApplications()) {
            if (app.getStatus().equals("ACCEPTED") &&
                    app.getTrip().getTripDate().equals(newTrip.getTripDate())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all users sorted by full name
     * @return sorted list of users
     */
    public ArrayList<User> getUsersSortedByName() {
        ArrayList<User> sortedUsers = new ArrayList<>(users);
        sortedUsers.sort((u1, u2) -> u1.getFullName().compareToIgnoreCase(u2.getFullName()));
        return sortedUsers;
    }

    /**
     * Get all volunteers
     * @return list of volunteers
     */
    public ArrayList<Volunteer> getAllVolunteers() {
        ArrayList<Volunteer> volunteers = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Volunteer) volunteers.add((Volunteer) user);
        }
        return volunteers;
    }

    /**
     * Get all staff
     * @return list of staff
     */
    public ArrayList<Staff> getAllStaff() {
        ArrayList<Staff> staffList = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Staff) staffList.add((Staff) user);
        }
        return staffList;
    }
}
