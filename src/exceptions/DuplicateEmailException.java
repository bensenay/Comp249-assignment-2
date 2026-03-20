//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package exceptions;

// UNCHECKED exception (extends RuntimeException) — thrown when someone tries to add
// a client whose email already belongs to another client in the system.
// Emails must be unique across the whole client array.
// We make it unchecked because this is really a programming/data error that 
// should be caught at the point of insertion.
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }

    public DuplicateEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
