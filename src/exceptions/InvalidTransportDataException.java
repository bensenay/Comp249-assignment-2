//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package exceptions;

// checked exception — thrown when transportation data breaks the rules
// (negative luggage, bus with 0 stops, unknown transport type in CSV, etc.)
public class InvalidTransportDataException extends Exception {

    public InvalidTransportDataException(String message) {
        super(message);
    }

    public InvalidTransportDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
