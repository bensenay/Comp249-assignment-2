//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

// Abstract base class for all transportation types (Flight, Train, Bus).
// Each subclass has its own cost calculation — polymorphism in action.
// A2: added a loading constructor that accepts a fixed ID for CSV restore,
//     and validation hooks used by subclass constructors.
public abstract class Transportation {

    protected String transportationId; // auto-generated (TR3001, TR3002...) or loaded from file
    protected String companyName, departureCity, arrivalCity;
    protected static int nextId = 3001; // static counter shared by all subclasses

    // helper — auto-generates the next transportation ID
    private static String generateTransportationId() {
        return "TR" + (nextId++);
    }

    // ---------- constructors ----------

    // default constructor
    public Transportation() {
        this.transportationId = generateTransportationId();
        this.companyName = "";
        this.departureCity = "";
        this.arrivalCity = "";
    }

    // main parameterized constructor — auto-generates ID
    public Transportation(String companyName, String departureCity, String arrivalCity) {
        this.transportationId = generateTransportationId();
        this.companyName = companyName;
        this.departureCity = departureCity;
        this.arrivalCity = arrivalCity;
    }

    // loading constructor — used by TransportFileManager to restore a specific ID from CSV.
    // We update nextId so future auto-generated IDs don't crash into loaded ones.
    public Transportation(String fixedId, String companyName, String departureCity, String arrivalCity) {
        this.transportationId = fixedId;
        this.companyName = companyName;
        this.departureCity = departureCity;
        this.arrivalCity = arrivalCity;

        // bump nextId past whatever we just loaded (strip the "TR" prefix)
        try {
            int num = Integer.parseInt(fixedId.substring(2));
            if (num >= nextId) nextId = num + 1;
        } catch (NumberFormatException e) {
            // non-standard format — leave counter alone
        }
    }

    // copy constructor — gives the copy a brand-new ID
    public Transportation(Transportation other) {
        this.transportationId = generateTransportationId();
        this.companyName = other.companyName;
        this.departureCity = other.departureCity;
        this.arrivalCity = other.arrivalCity;
    }

    // ---------- getters ----------

    public String getTransportationId() { return transportationId; }
    public String getCompanyName()      { return companyName; }
    public String getDepartureCity()    { return departureCity; }
    public String getArrivalCity()      { return arrivalCity; }

    // ---------- setters ----------

    public void setCompanyName(String companyName)   { this.companyName = companyName; }
    public void setDepartureCity(String departureCity) { this.departureCity = departureCity; }
    public void setArrivalCity(String arrivalCity)   { this.arrivalCity = arrivalCity; }

    // ---------- abstract methods ----------

    // each subclass calculates its cost differently (polymorphism requirement)
    public abstract double calculateCost(int numberOfDays);

    // deep copy — implemented by each subclass
    public abstract Transportation copy();

    // ---------- toString / equals ----------

    @Override
    public String toString() {
        return "Transportation ID: " + transportationId + ", Company: " + companyName
                + ", Departure: " + departureCity + ", Arrival: " + arrivalCity;
    }

    // equality ignores the auto-generated ID — same company/route = same transport
    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        Transportation other = (Transportation) obj;
        return this.companyName.equals(other.companyName)
                && this.departureCity.equals(other.departureCity)
                && this.arrivalCity.equals(other.arrivalCity);
    }
}
