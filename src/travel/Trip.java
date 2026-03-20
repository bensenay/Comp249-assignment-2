//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import client.Client;
import exceptions.InvalidTripDataException;

// Trip — links a client to a destination, with optional transportation and accommodation.
// A2: added validation (price ≥ $100, duration 1-20 days, trip ID format),
//     explicit clientId field (needed by dashboard + CSV),
//     accommodationId/transportationId strings (needed for CSV save/load),
//     and a loading constructor that accepts a fixed trip ID.
public class Trip {

    private static int nextId = 2001; // trip IDs start at T2001

    private String tripId;
    private String destination;
    private int durationInDays;
    private double basePrice;

    // string IDs — stored separately so we can write them to CSV without needing the full objects
    private String clientId;
    private String transportationId; // can be empty/null if no transport assigned
    private String accommodationId;  // can be empty/null if no accom assigned

    // actual object references — resolved by SmartTravelService after loading
    private Client client;
    private Transportation transportation;
    private Accommodation accommodation;

    // auto-ID helper
    private static String generateTripId() {
        return "T" + nextId++;
    }

    // ---------- constructors ----------

    // default constructor
    public Trip() {
        this.tripId = generateTripId();
        this.destination = "Unknown";
        this.durationInDays = 1;
        this.basePrice = 100.0;
        this.clientId = "";
        this.transportationId = "";
        this.accommodationId = "";
    }

    // main parameterized constructor — used when creating trips through the service
    public Trip(String destination, int durationInDays, double basePrice,
                Client client, Transportation transportation, Accommodation accommodation)
            throws InvalidTripDataException {
        this.tripId = generateTripId();
        validateTripData(this.tripId, basePrice, durationInDays);
        this.destination = destination;
        this.durationInDays = durationInDays;
        this.basePrice = basePrice;
        this.client = client;
        this.clientId = (client != null) ? client.getClientId() : "";
        this.transportation = transportation;
        this.transportationId = (transportation != null) ? transportation.getTransportationId() : "";
        this.accommodation = accommodation;
        this.accommodationId = (accommodation != null) ? accommodation.getAccommodationId() : "";
    }

    // loading constructor — used by TripFileManager to restore a specific ID from CSV.
    // All string IDs are passed in; object references get resolved by SmartTravelService afterwards.
    public Trip(String fixedTripId, String destination, int durationInDays, double basePrice,
                String clientId, String transportationId, String accommodationId)
            throws InvalidTripDataException {
        validateTripId(fixedTripId);
        validateTripData(fixedTripId, basePrice, durationInDays);
        this.tripId = fixedTripId;
        this.destination = destination;
        this.durationInDays = durationInDays;
        this.basePrice = basePrice;
        this.clientId = (clientId != null) ? clientId : "";
        this.transportationId = (transportationId != null) ? transportationId : "";
        this.accommodationId = (accommodationId != null) ? accommodationId : "";
        this.client = null;
        this.transportation = null;
        this.accommodation = null;

        // keep the auto-ID counter ahead of loaded values
        try {
            int num = Integer.parseInt(fixedTripId.substring(1));
            if (num >= nextId) nextId = num + 1;
        } catch (NumberFormatException e) {
            // non-numeric suffix — leave counter alone
        }
    }

    // copy constructor — new ID, same data (object refs shared, not deep-copied here)
    public Trip(Trip other) throws InvalidTripDataException {
        this.tripId = generateTripId();
        this.destination = other.destination;
        this.durationInDays = other.durationInDays;
        this.basePrice = other.basePrice;
        this.clientId = other.clientId;
        this.transportationId = other.transportationId;
        this.accommodationId = other.accommodationId;
        this.client = other.client;
        this.transportation = (other.transportation != null) ? other.transportation.copy() : null;
        this.accommodation  = (other.accommodation  != null) ? other.accommodation.copy()  : null;
    }

    // ---------- validation helpers ----------

    // trip ID must start with 'T' followed by digits — e.g. T2001, not X6008
    private static void validateTripId(String id) throws InvalidTripDataException {
        if (id == null || id.length() < 2 || id.charAt(0) != 'T')
            throw new InvalidTripDataException("Trip Error: Invalid tripId: " + id);
        for (int i = 1; i < id.length(); i++) {
            if (!Character.isDigit(id.charAt(i)))
                throw new InvalidTripDataException("Trip Error: Invalid tripId: " + id);
        }
    }

    // base price must be at least $100, and duration must be between 1 and 20 days
    private static void validateTripData(String id, double price, int days)
            throws InvalidTripDataException {
        if (price < 100.0)
            throw new InvalidTripDataException(
                    "Trip Error: Base price must be at least $100.00. Got: $" + price);
        if (days < 1 || days > 20)
            throw new InvalidTripDataException(
                    "Trip Error: Duration < 0: " + days + " (must be 1-20 days)");
    }

    // ---------- getters ----------

    public String getTripId()            { return tripId; }
    public String getDestination()       { return destination; }
    public int getDurationInDays()       { return durationInDays; }
    public double getBasePrice()         { return basePrice; }
    public String getClientId()          { return clientId; }
    public String getTransportationId()  { return transportationId; }
    public String getAccommodationId()   { return accommodationId; }
    public Client getClient()            { return client; }
    public Transportation getTransportation() { return transportation; }
    public Accommodation getAccommodation()   { return accommodation; }

    // ---------- setters ----------

    public void setDestination(String destination)      { this.destination = destination; }
    public void setDurationInDays(int durationInDays)   { this.durationInDays = durationInDays; }
    public void setBasePrice(double basePrice)          { this.basePrice = basePrice; }

    public void setClient(Client client) {
        this.client = client;
        this.clientId = (client != null) ? client.getClientId() : "";
    }

    public void setTransportation(Transportation transportation) {
        this.transportation = transportation;
        this.transportationId = (transportation != null) ? transportation.getTransportationId() : "";
    }

    public void setAccommodation(Accommodation accommodation) {
        this.accommodation = accommodation;
        this.accommodationId = (accommodation != null) ? accommodation.getAccommodationId() : "";
    }

    // called by service after resolving IDs from file — sets all three objects at once
    public void resolveReferences(Client client, Transportation transportation, Accommodation accommodation) {
        this.client = client;
        this.transportation = transportation;
        this.accommodation = accommodation;
        // note: we deliberately leave the ID strings untouched — they're the ground truth from the file
    }

    // ---------- cost calculation ----------

    // adds up basePrice + transport cost + accommodation cost using polymorphism
    public double calculateTotalCost() {
        double transportCost = (transportation != null)
                ? transportation.calculateCost(durationInDays) : 0.0;
        double accomCost = (accommodation != null)
                ? accommodation.calculateCost(durationInDays) : 0.0;
        return basePrice + transportCost + accomCost;
    }

    // ---------- toString / equals ----------

    @Override
    public String toString() {
        return "Trip{tripId='" + tripId + "', destination='" + destination
                + "', durationInDays=" + durationInDays + ", basePrice=" + basePrice
                + ", clientId='" + clientId + "'"
                + ", transportation=" + (transportation == null ? "none" : transportation.getTransportationId())
                + ", accommodation=" + (accommodation == null ? "none" : accommodation.getAccommodationId())
                + ", totalCost=" + String.format("%.2f", calculateTotalCost()) + "}";
    }

    // equality ignores the auto-generated trip ID — same route/client/price = same trip
    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        Trip other = (Trip) obj;
        if (durationInDays != other.durationInDays) return false;
        if (Double.compare(basePrice, other.basePrice) != 0) return false;
        if (destination == null ? other.destination != null : !destination.equals(other.destination)) return false;
        if (clientId == null ? other.clientId != null : !clientId.equals(other.clientId)) return false;
        if (transportation == null ? other.transportation != null : !transportation.equals(other.transportation)) return false;
        if (accommodation == null ? other.accommodation != null : !accommodation.equals(other.accommodation)) return false;
        return true;
    }
}
