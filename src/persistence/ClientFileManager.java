//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package persistence;

import client.Client;
import exceptions.DuplicateEmailException;
import exceptions.InvalidClientDataException;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// ClientFileManager — handles reading and writing the clients CSV file.
// CSV format (semicolon-separated, NO header row):
//   ClientID;firstName;lastName;email
//   e.g.  C1001;Sophia;Rossi;sophia.rossi@italy.com
//
// On load: invalid lines are logged via ErrorLogger and skipped (graceful degradation).
// Duplicate emails are also caught and logged.
public class ClientFileManager {

    // ---------- save ----------

    // writes all valid clients[0..clientCount) to filePath as CSV
    public static void saveClients(Client[] clients, int clientCount, String filePath)
            throws IOException {
        PrintWriter out = new PrintWriter(filePath);
        for (int i = 0; i < clientCount; i++) {
            if (clients[i] != null) {
                // format: ClientID;firstName;lastName;email
                out.println(clients[i].getClientId() + ";"
                        + clients[i].getFirstName() + ";"
                        + clients[i].getLastName() + ";"
                        + clients[i].getEmail());
            }
        }
        out.close();
        System.out.println("[ClientFileManager] Saved " + clientCount + " client(s) to " + filePath);
    }

    // ---------- load ----------

    // reads clients from filePath, populates the clients[] array, returns the valid count loaded.
    // Bad records are logged to ErrorLogger and skipped — we never crash on dirty data.
    // The emailCheck[] array lets us detect duplicates without any extra data structures.
    public static int loadClients(Client[] clients, String filePath) throws IOException {
        int count = 0;
        int recordNumber = 0;

        // to detect duplicate emails we keep a simple parallel array of emails seen so far
        String[] seenEmails = new String[clients.length];
        int seenCount = 0;

        Scanner scanner = new Scanner(new File(filePath));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            recordNumber++;

            // skip blank lines
            if (line.isEmpty()) continue;

            // split on semicolon; must have exactly 4 parts
            String[] parts = line.split(";");
            if (parts.length != 4) {
                ErrorLogger.log("Invalid Client Exception",
                        "Record number " + recordNumber + " in clients file. Must have 4 columns");
                continue;
            }

            String clientId  = parts[0].trim();
            String firstName = parts[1].trim();
            String lastName  = parts[2].trim();
            String email     = parts[3].trim();

            // check for duplicate email before constructing the object
            boolean duplicateEmail = false;
            for (int i = 0; i < seenCount; i++) {
                if (seenEmails[i].equalsIgnoreCase(email)) {
                    duplicateEmail = true;
                    break;
                }
            }

            if (duplicateEmail) {
                ErrorLogger.log("DuplicateEmailException",
                        "Duplicate email detected: Record number " + recordNumber
                        + " in clients has an email which already exists for another user.");
                continue;
            }

            // try to create the Client — constructor validates name and email
            try {
                Client c = new Client(clientId, firstName, lastName, email);
                clients[count++] = c;
                seenEmails[seenCount++] = email; // mark this email as seen
            } catch (InvalidClientDataException e) {
                ErrorLogger.log("Invalid Client Exception",
                        "Record number " + recordNumber + " in clients file. " + e.getMessage());
            }

            // stop if we've hit the array capacity
            if (count >= clients.length) break;
        }

        scanner.close();
        System.out.println("[ClientFileManager] Loaded " + count + " client(s) from " + filePath);
        return count;
    }
}
