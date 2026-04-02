package Assignment_one;

import java.io.Serializable;

/**
 * Abstract Assignment_one.User class representing a user in the Assignment_one.CRS system
 * @author Aaditya kumar jaiswal
 * @studentID e2300549
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String fullName;
    private String phone;

    /**
     * Constructor for Assignment_one.User
     * @param username the username
     * @param password the password
     * @param fullName the full name
     * @param phone the phone number
     */
    public User(String username, String password, String fullName, String phone) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
    }

    /** Abstract method to view trips */
    public abstract void viewTrips();

    /** @return username */
    public String getUsername() { return username; }

    /** @param username the username */
    public void setUsername(String username) { this.username = username; }

    /** @return password */
    public String getPassword() { return password; }

    /** @param password the password */
    public void setPassword(String password) { this.password = password; }

    /** @return full name */
    public String getFullName() { return fullName; }

    /** @param fullName the full name */
    public void setFullName(String fullName) { this.fullName = fullName; }

    /** @return phone number */
    public String getPhone() { return phone; }

    /** @param phone the phone number */
    public void setPhone(String phone) { this.phone = phone; }

    /**
     * Validate login credentials
     * @param username the username
     * @param password the password
     * @return true if credentials match
     */
    public boolean validateLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    @Override
    public String toString() {
        return "Username: " + username + ", Name: " + fullName + ", Phone: " + phone;
    }
}
