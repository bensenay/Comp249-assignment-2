//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import exceptions.InvalidTransportDataException;

// Train — subclass of Transportation.
// Business class gets a 25% fare surcharge; Economy rides at the base fare.
// A2: added a loading constructor for CSV restore.
public class Train extends Transportation {

    private String trainType;  // e.g. "TGV", "Shinkansen", "Acela"
    private String seatClass;  // "Business" or "Economy" — affects cost
    private double fare;

    // ---------- constructors ----------

    // default constructor
    public Train() {
        super();
        this.trainType = "Unknown";
        this.seatClass = "Unknown";
        this.fare = 0.0;
    }

    // main parameterized constructor
    public Train(String trainType, String seatClass,
                 String companyName, String departureCity, String arrivalCity,
                 double fare) throws InvalidTransportDataException {
        super(companyName, departureCity, arrivalCity);
        validateFare(fare);
        this.trainType = trainType;
        this.seatClass = seatClass;
        this.fare = fare;
    }

    // loading constructor — restores a specific ID from CSV
    public Train(String fixedId, String trainType, String seatClass,
                 String companyName, String departureCity, String arrivalCity,
                 double fare) throws InvalidTransportDataException {
        super(fixedId, companyName, departureCity, arrivalCity);
        validateFare(fare);
        this.trainType = trainType;
        this.seatClass = seatClass;
        this.fare = fare;
    }

    // copy constructor — new ID
    public Train(Train other) {
        super(other);
        this.trainType = other.trainType;
        this.seatClass = other.seatClass;
        this.fare = other.fare;
    }

    // ---------- validation helper ----------

    private static void validateFare(double fare) throws InvalidTransportDataException {
        if (fare < 0)
            throw new InvalidTransportDataException("Transport Error: Fare cannot be negative: " + fare);
    }

    // ---------- getters ----------

    public String getTrainType() { return trainType; }
    public String getSeatClass() { return seatClass; }
    public double getFare()      { return fare; }

    // ---------- setters ----------

    public void setTrainType(String trainType) { this.trainType = trainType; }
    public void setSeatClass(String seatClass) { this.seatClass = seatClass; }

    public void setFare(double fare) throws InvalidTransportDataException {
        validateFare(fare);
        this.fare = fare;
    }

    // ---------- cost calculation ----------

    // Business class seats cost 25% more; everything else rides at base fare
    @Override
    public double calculateCost(int numberOfDays) {
        double multiplier = seatClass.equalsIgnoreCase("Business") ? 1.25 : 1.0;
        return fare * multiplier;
    }

    // ---------- toString / equals / copy ----------

    @Override
    public String toString() {
        return super.toString() + ", Train Type: " + trainType + ", Seat Class: " + seatClass;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        Train other = (Train) obj;
        return this.trainType.equals(other.trainType)
                && this.seatClass.equals(other.seatClass)
                && super.equals(other);
    }

    @Override
    public Transportation copy() {
        return new Train(this);
    }
}
