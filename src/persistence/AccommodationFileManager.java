//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package persistence;

import travel.Accommodation;
import travel.Hotel;
import travel.Hostel;
import exceptions.InvalidAccommodationDataException;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// AccommodationFileManager — reads and writes the accommodations CSV file.
// CSV format (semicolon-separated, NO header row):
//   HOTEL;A4001;Hilton Rome;Rome;280.00;4
//   HOSTEL;A4002;Rome Backpackers;Rome;55.00;6
//
// Type prefix (HOTEL/HOSTEL) tells us which subclass to create — polymorphism again.
// Bad records (unknown type, bad price, bad stars, hostel over $150) are logged and skipped.
public class AccommodationFileManager {

    // ---------- save ----------

    // writes all accommodations[0..count) to filePath in CSV format.
    // Uses instanceof to figure out which type we're dealing with and write correct fields.
    public static void saveAccommodations(Accommodation[] accommodations, int count, String filePath)
            throws IOException {
        PrintWriter out = new PrintWriter(filePath);

        for (int i = 0; i < count; i++) {
            if (accommodations[i] == null) continue;
            Accommodation a = accommodations[i];

            if (a instanceof Hotel) {
                Hotel h = (Hotel) a;
                // HOTEL;ID;name;location;pricePerNight;starRating
                out.println("HOTEL;" + h.getAccommodationId() + ";" + h.getName() + ";"
                        + h.getLocation() + ";" + h.getPricePerNight() + ";" + h.getStarRating());

            } else if (a instanceof Hostel) {
                Hostel hs = (Hostel) a;
                // HOSTEL;ID;name;location;pricePerNight;bedsPerRoom
                out.println("HOSTEL;" + hs.getAccommodationId() + ";" + hs.getName() + ";"
                        + hs.getLocation() + ";" + hs.getPricePerNight() + ";" + hs.getNumberOfBedsPerRoom());
            }
        }

        out.close();
        System.out.println("[AccommodationFileManager] Saved " + count + " accommodation(s) to " + filePath);
    }

    // ---------- load ----------

    // reads accommodations from filePath, fills the array, returns valid count.
    // Handles HOTEL and HOSTEL — anything else (HOME, MOTEL, etc.) gets logged and skipped.
    public static int loadAccommodations(Accommodation[] accommodations, String filePath)
            throws IOException {
        int count = 0;
        int recordNumber = 0;

        Scanner scanner = new Scanner(new File(filePath));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            recordNumber++;

            if (line.isEmpty()) continue;

            String[] parts = line.split(";");
            // all records need at least 6 fields: TYPE;ID;name;location;price;extra
            if (parts.length < 6) {
                ErrorLogger.log("Invalid Accommodation Exception",
                        "Record number " + recordNumber + " in accommodations file. Must have at least 6 columns");
                continue;
            }

            String type = parts[0].trim().toUpperCase();
            String id   = parts[1].trim();

            try {
                Accommodation a = null;

                switch (type) {
                    case "HOTEL":
                        // HOTEL;ID;name;location;pricePerNight;starRating
                        String hotelName     = parts[2].trim();
                        String hotelLocation = parts[3].trim();
                        double hotelPrice    = Double.parseDouble(parts[4].trim());
                        int stars            = Integer.parseInt(parts[5].trim());
                        a = new Hotel(id, hotelName, hotelLocation, hotelPrice, stars);
                        break;

                    case "HOSTEL":
                        // HOSTEL;ID;name;location;pricePerNight;bedsPerRoom
                        String hostelName     = parts[2].trim();
                        String hostelLocation = parts[3].trim();
                        double hostelPrice    = Double.parseDouble(parts[4].trim());
                        int beds              = Integer.parseInt(parts[5].trim());
                        a = new Hostel(id, hostelName, hostelLocation, hostelPrice, beds);
                        break;

                    default:
                        // unknown type like HOME — log it and skip the record
                        ErrorLogger.log("Invalid Accommodation Exception",
                                "Record number " + recordNumber + " in accommodations file. "
                                + "Accommodation Error: Unknown Accommodation type: " + type);
                        continue;
                }

                accommodations[count++] = a;

            } catch (InvalidAccommodationDataException e) {
                ErrorLogger.log("Invalid Accommodation Exception",
                        "Record number " + recordNumber + " in accommodations file. " + e.getMessage());
            } catch (NumberFormatException e) {
                ErrorLogger.log("Invalid Accommodation Exception",
                        "Record number " + recordNumber + " in accommodations file. Bad numeric value: " + e.getMessage());
            }

            if (count >= accommodations.length) break;
        }

        scanner.close();
        System.out.println("[AccommodationFileManager] Loaded " + count + " accommodation(s) from " + filePath);
        return count;
    }
}
