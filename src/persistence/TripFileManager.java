//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package persistence;

import travel.Trip;
import travel.Transportation;
import travel.Accommodation;
import client.Client;
import exceptions.InvalidTripDataException;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// TripFileManager — reads and writes the trips CSV file.
// CSV format (semicolon-separated, NO header row):
//   TripID;ClientID;AccommodationID;TransportationID;Destination;DurationDays;BasePrice
//   e.g. T2001;C1001;A4001;TR3001;Paris;5;150.00
//
// AccommodationID and TransportationID are OPTIONAL — the field can be empty (;;).
// At least ONE must be present though — enforced at service level not here.
//
// This manager only creates Trip objects with string IDs.
// SmartTravelService is responsible for resolving those IDs into actual object references
// (that's why we load clients first, then transports/accom, then trips).
public class TripFileManager {

    // ---------- save ----------

    // writes trips[0..count) to filePath. ID strings are used directly so we never
    // need to null-check the actual object references during save.
    public static void saveTrips(Trip[] trips, int count, String filePath) throws IOException {
        PrintWriter out = new PrintWriter(filePath);

        for (int i = 0; i < count; i++) {
            if (trips[i] == null) continue;
            Trip t = trips[i];
            // TripID;ClientID;AccommodationID;TransportationID;Destination;DurationDays;BasePrice
            out.println(t.getTripId() + ";"
                    + t.getClientId() + ";"
                    + t.getAccommodationId() + ";"
                    + t.getTransportationId() + ";"
                    + t.getDestination() + ";"
                    + t.getDurationInDays() + ";"
                    + t.getBasePrice());
        }

        out.close();
        System.out.println("[TripFileManager] Saved " + count + " trip(s) to " + filePath);
    }

    // ---------- load ----------

    // reads trips from filePath. Validates each record, creates Trip objects, returns valid count.
    // We pass in the already-loaded clients/transports/accommodations arrays so we can:
    //   1. Verify that referenced IDs actually exist (EntityNotFoundException if not)
    //   2. Resolve the string IDs into actual object references right here
    //
    // This means trips MUST be loaded LAST — after all other entities are in memory.
    public static int loadTrips(Trip[] trips, String filePath,
                                Client[] clients, int clientCount,
                                Transportation[] transportations, int transportCount,
                                Accommodation[] accommodations, int accomCount) throws IOException {
        int count = 0;
        int recordNumber = 0;

        Scanner scanner = new Scanner(new File(filePath));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            recordNumber++;

            if (line.isEmpty()) continue;

            String[] parts = line.split(";", -1); // -1 keeps empty trailing fields
            // we need exactly 7 fields
            if (parts.length != 7) {
                ErrorLogger.log("Invalid Trip Exception",
                        "Record number " + recordNumber + " in trips file. Must have 7 columns");
                continue;
            }

            String tripId      = parts[0].trim();
            String clientId    = parts[1].trim();
            String accomId     = parts[2].trim();   // can be empty
            String transportId = parts[3].trim();   // can be empty
            String destination = parts[4].trim();
            String daysStr     = parts[5].trim();
            String priceStr    = parts[6].trim();

            // parse numeric fields first — catch format errors before doing anything else
            int days;
            double price;
            try {
                days  = Integer.parseInt(daysStr);
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                ErrorLogger.log("Invalid Trip Exception",
                        "Record number " + recordNumber + " in trips file. Bad numeric value.");
                continue;
            }

            // look up the client — mandatory, trip can't exist without one
            Client client = findClient(clients, clientCount, clientId);
            if (client == null) {
                ErrorLogger.log("Invalid Trip Exception",
                        "Record number " + recordNumber + " in trips file. "
                        + "Entity not found: ID = Client not found: " + clientId);
                continue;
            }

            // look up transportation — optional field, only validate if an ID was given
            Transportation transport = null;
            if (!transportId.isEmpty()) {
                transport = findTransport(transportations, transportCount, transportId);
                if (transport == null) {
                    ErrorLogger.log("Invalid Trip Exception",
                            "Record number " + recordNumber + " in trips file. "
                            + "Entity not found: ID = Transportation not found: " + transportId);
                    continue;
                }
            }

            // look up accommodation — optional field, only validate if an ID was given
            Accommodation accom = null;
            if (!accomId.isEmpty()) {
                accom = findAccom(accommodations, accomCount, accomId);
                if (accom == null) {
                    ErrorLogger.log("Invalid Trip Exception",
                            "Record number " + recordNumber + " in trips file. "
                            + "Entity not found: ID = Accommodation not found: " + accomId);
                    continue;
                }
            }

            // now try to build the Trip object — constructor validates ID format, price, and duration
            try {
                Trip t = new Trip(tripId, destination, days, price, clientId, transportId, accomId);
                t.resolveReferences(client, transport, accom);
                trips[count++] = t;

                // update the client's amountSpent since we just loaded a trip for them
                client.addSpent(t.calculateTotalCost());

            } catch (InvalidTripDataException e) {
                ErrorLogger.log("Invalid Trip Exception",
                        "Record number " + recordNumber + " in trips file. " + e.getMessage());
            }

            if (count >= trips.length) break;
        }

        scanner.close();
        System.out.println("[TripFileManager] Loaded " + count + " trip(s) from " + filePath);
        return count;
    }

    // ---------- private search helpers ----------
    // linear search through each array — no fancy data structures, just arrays as per spec

    private static Client findClient(Client[] clients, int count, String id) {
        for (int i = 0; i < count; i++) {
            if (clients[i] != null && clients[i].getClientId().equals(id))
                return clients[i];
        }
        return null; // null = not found; caller logs the error
    }

    private static Transportation findTransport(Transportation[] transports, int count, String id) {
        for (int i = 0; i < count; i++) {
            if (transports[i] != null && transports[i].getTransportationId().equals(id))
                return transports[i];
        }
        return null;
    }

    private static Accommodation findAccom(Accommodation[] accommodations, int count, String id) {
        for (int i = 0; i < count; i++) {
            if (accommodations[i] != null && accommodations[i].getAccommodationId().equals(id))
                return accommodations[i];
        }
        return null;
    }
}
