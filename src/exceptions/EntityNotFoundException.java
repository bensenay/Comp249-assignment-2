//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package exceptions;

// checked exception — thrown when we search for a client, trip, transport, or accommodation
// by ID and nothing comes back (i.e., the ID just doesn't exist in our arrays)
public class EntityNotFoundException extends Exception {

    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
