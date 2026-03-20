//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package exceptions;

// checked exception — thrown when a client's attribute values break our business rules
// (empty name, bad email format, length too long, etc.)
// extends Exception so callers MUST handle or declare it
public class InvalidClientDataException extends Exception {

    // basic constructor — just pass a message explaining what went wrong
    public InvalidClientDataException(String message) {
        super(message);
    }

    // constructor with a cause — useful when wrapping a lower-level exception
    public InvalidClientDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
