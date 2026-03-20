//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import exceptions.InvalidTransportDataException;

// Bus — subclass of Transportation.
// Business rule (A2): a bus route MUST have at least 1 stop.
// Cost = baseFare * numberOfDays (buses are rented per day).
public class Bus extends Transportation {

    private String busCompany;
    private int numberOfStops;
    private double baseFare;

    // ---------- constructors ----------

    // default constructor
    public Bus() {
        super();
        this.busCompany = "Unknown";
        this.numberOfStops = 0;
        this.baseFare = 0.0;
    }

    // main parameterized constructor — validates the stop count
    public Bus(String busCompany, int numberOfStops,
               String companyName, String departureCity, String arrivalCity,
               double baseFare) throws InvalidTransportDataException {
        super(companyName, departureCity, arrivalCity);
        validateStops(numberOfStops);
        this.busCompany = busCompany;
        this.numberOfStops = numberOfStops;
        this.baseFare = baseFare;
    }

    // loading constructor — restores a specific ID from CSV
    public Bus(String fixedId, String busCompany, int numberOfStops,
               String companyName, String departureCity, String arrivalCity,
               double baseFare) throws InvalidTransportDataException {
        super(fixedId, companyName, departureCity, arrivalCity);
        validateStops(numberOfStops);
        this.busCompany = busCompany;
        this.numberOfStops = numberOfStops;
        this.baseFare = baseFare;
    }

    // copy constructor — new ID
    public Bus(Bus other) {
        super(other);
        this.busCompany = other.busCompany;
        this.numberOfStops = other.numberOfStops;
        this.baseFare = other.baseFare;
    }

    // ---------- validation helper ----------

    // spec says bus requires at least 1 stop — 0 stops makes no sense for a bus route
    private static void validateStops(int stops) throws InvalidTransportDataException {
        if (stops < 1)
            throw new InvalidTransportDataException(
                    "Transport Error: Bus requires at least 1 stop. Got: " + stops);
    }

    // ---------- getters ----------

    public String getBusCompany()   { return busCompany; }
    public int getNumberOfStops()   { return numberOfStops; }
    public double getBaseFare()     { return baseFare; }

    // ---------- setters ----------

    public void setBusCompany(String busCompany) { this.busCompany = busCompany; }

    public void setNumberOfStops(int numberOfStops) throws InvalidTransportDataException {
        validateStops(numberOfStops);
        this.numberOfStops = numberOfStops;
    }

    public void setBaseFare(double baseFare) { this.baseFare = baseFare; }

    // ---------- cost calculation ----------

    // buses are essentially hired per day, so we multiply the base daily fare by trip length
    @Override
    public double calculateCost(int numberOfDays) {
        return baseFare * numberOfDays;
    }

    // ---------- toString / equals / copy ----------

    @Override
    public String toString() {
        return super.toString() + ", Bus Company: " + busCompany
                + ", Number of Stops: " + numberOfStops;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        Bus other = (Bus) obj;
        return this.busCompany.equals(other.busCompany)
                && this.numberOfStops == other.numberOfStops
                && super.equals(other);
    }

    @Override
    public Transportation copy() {
        return new Bus(this);
    }
}
