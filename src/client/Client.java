//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package client;

import exceptions.InvalidClientDataException;
import exceptions.DuplicateEmailException;

// Client class — represents a travel agency customer.
// A2 additions: input validation via InvalidClientDataException, 
//               amountSpent to track how much each client has spent total,
//               DuplicateEmailException is thrown by the service layer (not here)
public class Client {

    private String clientId;   // unique ID like C1001, auto-generated or loaded from file
    private String firstName, lastName, email;
    private double amountSpent; // tracks total money spent across all trips — new in A2

    // static counter so each new client gets a unique numeric ID
    private static int nextId = 1001;

    // helper to auto-generate the next client ID
    private static String generateClientId() {
        return "C" + String.format("%03d", nextId++);
    }

    // ---------- constructors ----------

    // default constructor — creates a blank client with an auto-generated ID
    public Client() {
        this.clientId = generateClientId();
        this.firstName = "";
        this.lastName = "";
        this.email = "";
        this.amountSpent = 0.0;
    }

    // main parameterized constructor — validates all inputs before assigning
    public Client(String firstName, String lastName, String email)
            throws InvalidClientDataException {
        validateName(firstName, "First name");
        validateName(lastName, "Last name");
        validateEmail(email);
        this.clientId = generateClientId();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.amountSpent = 0.0;
    }

    // special constructor used by ClientFileManager when restoring from CSV —
    // lets us supply the exact ID that was saved instead of generating a new one
    public Client(String clientId, String firstName, String lastName, String email)
            throws InvalidClientDataException {
        validateName(firstName, "First name");
        validateName(lastName, "Last name");
        validateEmail(email);
        this.clientId = clientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.amountSpent = 0.0;

        // keep the auto-ID counter ahead of whatever we just loaded
        // so new clients get fresh IDs that don't clash with file data
        try {
            int num = Integer.parseInt(clientId.substring(1)); // strips the 'C'
            if (num >= nextId) nextId = num + 1;
        } catch (NumberFormatException e) {
            // non-standard ID format — just leave nextId alone
        }
    }

    // copy constructor — clones another client but gives the copy a brand-new ID
    public Client(Client other) throws InvalidClientDataException {
        validateName(other.firstName, "First name");
        validateName(other.lastName, "Last name");
        validateEmail(other.email);
        this.clientId = generateClientId();
        this.firstName = other.firstName;
        this.lastName = other.lastName;
        this.email = other.email;
        this.amountSpent = other.amountSpent;
    }

    // ---------- validation helpers ----------

    // names must be non-empty and at most 50 characters long
    private static void validateName(String name, String fieldName)
            throws InvalidClientDataException {
        if (name == null || name.trim().isEmpty())
            throw new InvalidClientDataException(fieldName + " cannot be empty.");
        if (name.length() > 50)
            throw new InvalidClientDataException(fieldName + " must be 50 characters or fewer.");
    }

    // email must contain '@' and '.', no spaces, and be ≤ 100 characters
    private static void validateEmail(String email) throws InvalidClientDataException {
        if (email == null || email.trim().isEmpty())
            throw new InvalidClientDataException("Email cannot be empty.");
        if (!email.contains("@") || !email.contains("."))
            throw new InvalidClientDataException("Email must contain '@' and '.'.");
        if (email.contains(" "))
            throw new InvalidClientDataException("Email cannot contain spaces.");
        if (email.length() > 100)
            throw new InvalidClientDataException("Email must be 100 characters or fewer.");
    }

    // ---------- getters ----------

    public String getClientId()    { return clientId; }
    public String getFirstName()   { return firstName; }
    public String getLastName()    { return lastName; }
    public String getEmail()       { return email; }
    public double getTotalSpent()  { return amountSpent; }

    // ---------- setters (all validated) ----------

    public void setFirstName(String firstName) throws InvalidClientDataException {
        validateName(firstName, "First name");
        this.firstName = firstName;
    }

    public void setLastName(String lastName) throws InvalidClientDataException {
        validateName(lastName, "Last name");
        this.lastName = lastName;
    }

    public void setEmail(String email) throws InvalidClientDataException {
        validateEmail(email);
        this.email = email;
    }

    // called by the service whenever a trip is added or its cost changes
    public void addSpent(double amount) {
        this.amountSpent += amount;
    }

    // reset spent amount — handy when recalculating from scratch after a reload
    public void resetSpent() {
        this.amountSpent = 0.0;
    }

    // ---------- toString / equals ----------

    @Override
    public String toString() {
        return "Client ID: " + clientId + ", Name: " + firstName + " " + lastName
                + ", Email: " + email + ", Total Spent: $" + String.format("%.2f", amountSpent);
    }

    // equality is based on name + email, NOT the auto-generated ID
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Client other = (Client) obj;
        return this.firstName.equals(other.firstName)
                && this.lastName.equals(other.lastName)
                && this.email.equals(other.email);
    }
}
