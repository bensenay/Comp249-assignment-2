//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import exceptions.InvalidAccommodationDataException;

// Abstract base class for all accommodation types (Hotel, Hostel).
// A2: added validation (pricePerNight > 0) and a loading constructor for CSV restore.
public abstract class Accommodation {

    protected String accommodationId; // auto-generated (A4001, A4002...) or loaded from file
    protected String name;
    protected String location;
    protected double pricePerNight;

    private static int nextId = 4001; // static counter for auto-generated IDs

    // helper — auto-generates the next accommodation ID
    private static String generateAccommodationId() {
        return "A" + (nextId++);
    }

    // ---------- constructors ----------

    // default constructor
    public Accommodation() {
        this.accommodationId = generateAccommodationId();
        this.name = "Unknown";
        this.location = "Unknown";
        this.pricePerNight = 0.0;
    }

    // main parameterized constructor — validates price before assigning
    public Accommodation(String name, String location, double pricePerNight)
            throws InvalidAccommodationDataException {
        validatePrice(pricePerNight);
        this.accommodationId = generateAccommodationId();
        this.name = name;
        this.location = location;
        this.pricePerNight = pricePerNight;
    }

    // loading constructor — used by AccommodationFileManager to restore a specific ID from CSV
    public Accommodation(String fixedId, String name, String location, double pricePerNight)
            throws InvalidAccommodationDataException {
        validatePrice(pricePerNight);
        this.accommodationId = fixedId;
        this.name = name;
        this.location = location;
        this.pricePerNight = pricePerNight;

        // make sure auto-ID counter doesn't collide with loaded IDs (strip the 'A' prefix)
        try {
            int num = Integer.parseInt(fixedId.substring(1));
            if (num >= nextId) nextId = num + 1;
        } catch (NumberFormatException e) {
            // non-standard ID — leave counter alone
        }
    }

    // copy constructor — new ID, same data
    public Accommodation(Accommodation other) {
        this.accommodationId = generateAccommodationId();
        this.name = other.name;
        this.location = other.location;
        this.pricePerNight = other.pricePerNight;
    }

    // ---------- validation helper ----------

    // price per night must be positive — you can't stay somewhere for free (or negative $)
    protected static void validatePrice(double price) throws InvalidAccommodationDataException {
        if (price <= 0)
            throw new InvalidAccommodationDataException(
                    "Accommodation Error: Price per night must be greater than $0. Got: " + price);
    }

    // ---------- abstract methods ----------

    // each subclass calculates its total cost differently
    public abstract double calculateCost(int numberOfDays);

    // deep copy — must be implemented by each subclass
    public abstract Accommodation copy();

    // ---------- getters ----------

    public String getAccommodationId() { return accommodationId; }
    public String getName()            { return name; }
    public String getLocation()        { return location; }
    public double getPricePerNight()   { return pricePerNight; }

    // ---------- setters ----------

    public void setName(String name)           { this.name = name; }
    public void setLocation(String location)   { this.location = location; }

    public void setPricePerNight(double pricePerNight) throws InvalidAccommodationDataException {
        validatePrice(pricePerNight);
        this.pricePerNight = pricePerNight;
    }

    // ---------- toString / equals ----------

    @Override
    public String toString() {
        return "Accommodation{accommodationId='" + accommodationId + "', name='" + name
                + "', location='" + location + "', pricePerNight=" + pricePerNight + "}";
    }

    // equality based on name, location, and price — NOT the auto-generated ID
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (this.getClass() != obj.getClass()) return false;
        Accommodation other = (Accommodation) obj;
        if (Double.compare(pricePerNight, other.pricePerNight) != 0) return false;
        if (name == null ? other.name != null : !name.equals(other.name)) return false;
        if (location == null ? other.location != null : !location.equals(other.location)) return false;
        return true;
    }
}
