//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package travel;

import exceptions.InvalidAccommodationDataException;

// Hotel — subclass of Accommodation.
// A2: star rating must be between 1 and 5 (InvalidAccommodationDataException if not).
// Cost = pricePerNight * numberOfDays + 10% surcharge.
public class Hotel extends Accommodation {

    private int starRating; // 1 to 5 stars

    // ---------- constructors ----------

    // default constructor
    public Hotel() {
        super();
        this.starRating = 1;
    }

    // main parameterized constructor — validates both price (via super) and star rating
    public Hotel(String name, String location, double pricePerNight, int starRating)
            throws InvalidAccommodationDataException {
        super(name, location, pricePerNight);
        validateStars(starRating);
        this.starRating = starRating;
    }

    // loading constructor — restores a specific ID from CSV
    public Hotel(String fixedId, String name, String location, double pricePerNight, int starRating)
            throws InvalidAccommodationDataException {
        super(fixedId, name, location, pricePerNight);
        validateStars(starRating);
        this.starRating = starRating;
    }

    // copy constructor — new ID
    public Hotel(Hotel other) {
        super(other);
        this.starRating = other.starRating;
    }

    // ---------- validation helper ----------

    // spec says stars must be 1-5; anything outside that range is invalid
    private static void validateStars(int stars) throws InvalidAccommodationDataException {
        if (stars < 1 || stars > 5)
            throw new InvalidAccommodationDataException(
                    "Accommodation Error: Star rating must be between 1 and 5. Got: " + stars);
    }

    // ---------- getters ----------

    public int getStarRating() { return starRating; }

    // ---------- setters ----------

    public void setStarRating(int starRating) throws InvalidAccommodationDataException {
        validateStars(starRating);
        this.starRating = starRating;
    }

    // ---------- cost calculation ----------

    // hotels charge a 10% service surcharge on top of the nightly rate
    @Override
    public double calculateCost(int numberOfDays) {
        return pricePerNight * numberOfDays * 1.10;
    }

    // ---------- toString / equals / copy ----------

    @Override
    public String toString() {
        return "Hotel{" + super.toString() + ", starRating=" + starRating
                + ", cost(1 night)=" + String.format("%.2f", calculateCost(1)) + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        Hotel other = (Hotel) obj;
        return this.starRating == other.starRating;
    }

    @Override
    public Accommodation copy() {
        return new Hotel(this);
    }
}
