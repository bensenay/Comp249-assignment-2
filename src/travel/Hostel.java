//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import exceptions.InvalidAccommodationDataException;

// Hostel — subclass of Accommodation.
// A2: business rule says hostels can't charge more than $150/night (budget stays only).
// Cost = pricePerNight * numberOfDays with a 15% discount (they're cheap, even cheaper in bulk).
public class Hostel extends Accommodation {

    private int numberOfBedsPerRoom; // dorm-style room, multiple beds

    // the max price a hostel is allowed to charge per night (spec requirement)
    private static final double MAX_HOSTEL_PRICE = 150.0;

    // ---------- constructors ----------

    // default constructor
    public Hostel() {
        super();
        this.numberOfBedsPerRoom = 1;
    }

    // main parameterized constructor — validates price (via super) and hostel-specific max price
    public Hostel(String name, String location, double pricePerNight, int numberOfBedsPerRoom)
            throws InvalidAccommodationDataException {
        super(name, location, pricePerNight);
        validateHostelPrice(pricePerNight);
        this.numberOfBedsPerRoom = numberOfBedsPerRoom;
    }

    // loading constructor — restores a specific ID from CSV
    public Hostel(String fixedId, String name, String location, double pricePerNight, int numberOfBedsPerRoom)
            throws InvalidAccommodationDataException {
        super(fixedId, name, location, pricePerNight);
        validateHostelPrice(pricePerNight);
        this.numberOfBedsPerRoom = numberOfBedsPerRoom;
    }

    // copy constructor — new ID
    public Hostel(Hostel other) {
        super(other);
        this.numberOfBedsPerRoom = other.numberOfBedsPerRoom;
    }

    // ---------- validation helper ----------

    // hostels are budget accommodation — spec caps them at $150/night
    private static void validateHostelPrice(double price) throws InvalidAccommodationDataException {
        if (price > MAX_HOSTEL_PRICE)
            throw new InvalidAccommodationDataException(
                    "Accommodation Error: Hostel price cannot exceed $" + MAX_HOSTEL_PRICE
                    + "/night. Got: $" + price);
    }

    // ---------- getters ----------

    public int getNumberOfBedsPerRoom() { return numberOfBedsPerRoom; }

    // ---------- setters ----------

    public void setNumberOfBedsPerRoom(int numberOfBedsPerRoom) {
        this.numberOfBedsPerRoom = numberOfBedsPerRoom;
    }

    @Override
    public void setPricePerNight(double pricePerNight) throws InvalidAccommodationDataException {
        validatePrice(pricePerNight);       // parent check: must be > 0
        validateHostelPrice(pricePerNight); // hostel check: must be ≤ $150
        this.pricePerNight = pricePerNight;
    }

    // ---------- cost calculation ----------

    // hostels give a 15% discount for budget-minded travelers
    @Override
    public double calculateCost(int numberOfDays) {
        return pricePerNight * numberOfDays * 0.85;
    }

    // ---------- toString / equals / copy ----------

    @Override
    public String toString() {
        return "Hostel{" + super.toString() + ", numberOfBedsPerRoom=" + numberOfBedsPerRoom
                + ", cost(1 night)=" + String.format("%.2f", calculateCost(1)) + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        Hostel other = (Hostel) obj;
        return this.numberOfBedsPerRoom == other.numberOfBedsPerRoom;
    }

    @Override
    public Accommodation copy() {
        return new Hostel(this);
    }
}
