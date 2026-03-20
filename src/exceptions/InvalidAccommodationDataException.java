//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package exceptions;

// checked exception — thrown when accommodation data violates business rules
// (price ≤ 0, stars out of 1-5, hostel over $150/night, unknown type in CSV, etc.)
public class InvalidAccommodationDataException extends Exception {

    public InvalidAccommodationDataException(String message) {
        super(message);
    }

    public InvalidAccommodationDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
