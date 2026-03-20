//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import exceptions.InvalidTransportDataException;

// Flight — subclass of Transportation.
// A2: luggage allowance must be ≥ 0 kg (InvalidTransportDataException if not).
// Cost = ticket price + $40 baggage fee if luggage > 23 kg.
public class Flight extends Transportation {

    private String airlineName;
    private double luggageAllowanceKg;
    private double ticketPrice;

    // ---------- constructors ----------

    // default constructor
    public Flight() {
        super();
        this.airlineName = "Unknown Airline";
        this.luggageAllowanceKg = 20.0;
        this.ticketPrice = 200.0;
    }

    // main parameterized constructor — validates luggage allowance
    public Flight(String airlineName, double luggageAllowanceKg,
                  String companyName, String departureCity, String arrivalCity,
                  double ticketPrice) throws InvalidTransportDataException {
        super(companyName, departureCity, arrivalCity);
        validateLuggage(luggageAllowanceKg);
        this.airlineName = airlineName;
        this.luggageAllowanceKg = luggageAllowanceKg;
        this.ticketPrice = ticketPrice;
    }

    // loading constructor — uses the fixed ID from the CSV file
    public Flight(String fixedId, String airlineName, double luggageAllowanceKg,
                  String companyName, String departureCity, String arrivalCity,
                  double ticketPrice) throws InvalidTransportDataException {
        super(fixedId, companyName, departureCity, arrivalCity);
        validateLuggage(luggageAllowanceKg);
        this.airlineName = airlineName;
        this.luggageAllowanceKg = luggageAllowanceKg;
        this.ticketPrice = ticketPrice;
    }

    // copy constructor — new ID, same data
    public Flight(Flight other) {
        super(other);
        this.airlineName = other.airlineName;
        this.luggageAllowanceKg = other.luggageAllowanceKg;
        this.ticketPrice = other.ticketPrice;
    }

    // ---------- validation helper ----------

    // luggage must be non-negative — you can't have negative kilograms
    private static void validateLuggage(double kg) throws InvalidTransportDataException {
        if (kg < 0)
            throw new InvalidTransportDataException(
                    "Transport Error: Luggage allowance cannot be negative: " + kg + " kg");
    }

    // ---------- getters ----------

    public String getAirlineName()       { return airlineName; }
    public double getLuggageAllowanceKg(){ return luggageAllowanceKg; }
    public double getTicketPrice()       { return ticketPrice; }

    // ---------- setters (validated) ----------

    public void setAirlineName(String airlineName)   { this.airlineName = airlineName; }
    public void setTicketPrice(double ticketPrice)   { this.ticketPrice = ticketPrice; }

    public void setLuggageAllowanceKg(double kg) throws InvalidTransportDataException {
        validateLuggage(kg);
        this.luggageAllowanceKg = kg;
    }

    // ---------- cost calculation ----------

    // flat ticket price + $40 baggage fee if luggage exceeds 23 kg
    @Override
    public double calculateCost(int numberOfDays) {
        double baggageFee = (luggageAllowanceKg > 23) ? 40.0 : 0.0;
        return ticketPrice + baggageFee;
    }

    // ---------- toString / equals / copy ----------

    @Override
    public String toString() {
        return super.toString() + ", Airline: " + airlineName
                + ", Luggage Allowance: " + luggageAllowanceKg + " kg";
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        Flight other = (Flight) obj;
        return this.airlineName.equals(other.airlineName)
                && this.luggageAllowanceKg == other.luggageAllowanceKg
                && super.equals(other);
    }

    @Override
    public Transportation copy() {
        return new Flight(this);
    }
}
