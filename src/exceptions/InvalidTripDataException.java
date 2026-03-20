//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package exceptions;

// checked exception — thrown when a trip violates business rules
// (negative price, bad duration, client ID that doesn't exist, bad trip ID format, etc.)
public class InvalidTripDataException extends Exception {

    public InvalidTripDataException(String message) {
        super(message);
    }

    public InvalidTripDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
