//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package persistence;

import travel.Transportation;
import travel.Flight;
import travel.Train;
import travel.Bus;
import exceptions.InvalidTransportDataException;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// TransportFileManager — reads and writes the transports CSV file.
// CSV format (semicolon-separated, NO header row):
//   FLIGHT;TR3001;Alitalia;JFK;FCO;850.00;23.0
//   TRAIN;TR3002;Shinkansen;Tokyo;Kyoto;250.00;HighSpeed
//   BUS;TR3003;Greyhound;NYC;Boston;75.00;3
//
// The type prefix (FLIGHT/TRAIN/BUS) determines which subclass gets created — polymorphic loading.
// Bad records are logged and skipped gracefully.
public class TransportFileManager {

    // ---------- save ----------

    // writes all transportations[0..count) to filePath in CSV format.
    // We detect the subclass type using instanceof and write the correct prefix + fields.
    public static void saveTransportations(Transportation[] transportations, int count, String filePath)
            throws IOException {
        PrintWriter out = new PrintWriter(filePath);

        for (int i = 0; i < count; i++) {
            if (transportations[i] == null) continue;
            Transportation t = transportations[i];

            if (t instanceof Flight) {
                Flight f = (Flight) t;
                // FLIGHT;ID;company;departure;arrival;ticketPrice;luggageKg
                out.println("FLIGHT;" + f.getTransportationId() + ";" + f.getCompanyName() + ";"
                        + f.getDepartureCity() + ";" + f.getArrivalCity() + ";"
                        + f.getTicketPrice() + ";" + f.getLuggageAllowanceKg());

            } else if (t instanceof Train) {
                Train tr = (Train) t;
                // TRAIN;ID;company;departure;arrival;fare;seatClass
                out.println("TRAIN;" + tr.getTransportationId() + ";" + tr.getCompanyName() + ";"
                        + tr.getDepartureCity() + ";" + tr.getArrivalCity() + ";"
                        + tr.getFare() + ";" + tr.getSeatClass());

            } else if (t instanceof Bus) {
                Bus b = (Bus) t;
                // BUS;ID;company;departure;arrival;baseFare;numberOfStops
                out.println("BUS;" + b.getTransportationId() + ";" + b.getCompanyName() + ";"
                        + b.getDepartureCity() + ";" + b.getArrivalCity() + ";"
                        + b.getBaseFare() + ";" + b.getNumberOfStops());
            }
        }

        out.close();
        System.out.println("[TransportFileManager] Saved " + count + " transport(s) to " + filePath);
    }

    // ---------- load ----------

    // reads transportations from filePath, fills the array, returns valid count.
    // Handles FLIGHT/TRAIN/BUS — anything else gets logged as an unknown type.
    public static int loadTransportations(Transportation[] transportations, String filePath)
            throws IOException {
        int count = 0;
        int recordNumber = 0;

        Scanner scanner = new Scanner(new File(filePath));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            recordNumber++;

            if (line.isEmpty()) continue;

            String[] parts = line.split(";");
            // all records need at least 7 fields: TYPE;ID;company;dep;arr;price;extra
            if (parts.length < 7) {
                ErrorLogger.log("Invalid Transportation Exception",
                        "Record number " + recordNumber + " in transports file. Must have at least 7 columns");
                continue;
            }

            String type = parts[0].trim().toUpperCase();
            String id   = parts[1].trim();

            try {
                Transportation t = null;

                switch (type) {
                    case "FLIGHT":
                        // FLIGHT;ID;company;departure;arrival;ticketPrice;luggageKg
                        String flightCompany = parts[2].trim();
                        String departure     = parts[3].trim();
                        String arrival       = parts[4].trim();
                        double ticketPrice   = Double.parseDouble(parts[5].trim());
                        double luggage       = Double.parseDouble(parts[6].trim());
                        t = new Flight(id, flightCompany, luggage, flightCompany, departure, arrival, ticketPrice);
                        break;

                    case "TRAIN":
                        // TRAIN;ID;company;departure;arrival;fare;seatClass
                        String trainCompany = parts[2].trim();
                        String trainDep     = parts[3].trim();
                        String trainArr     = parts[4].trim();
                        double fare         = Double.parseDouble(parts[5].trim());
                        String seatClass    = parts[6].trim();
                        t = new Train(id, seatClass, seatClass, trainCompany, trainDep, trainArr, fare);
                        break;

                    case "BUS":
                        // BUS;ID;company;departure;arrival;baseFare;numberOfStops
                        String busCompany = parts[2].trim();
                        String busDep     = parts[3].trim();
                        String busArr     = parts[4].trim();
                        double baseFare   = Double.parseDouble(parts[5].trim());
                        int stops         = Integer.parseInt(parts[6].trim());
                        t = new Bus(id, busCompany, stops, busCompany, busDep, busArr, baseFare);
                        break;

                    default:
                        // unknown type like CRUISE — log it and skip
                        ErrorLogger.log("Invalid Transportation Exception",
                                "Record number " + recordNumber + " in transports file. "
                                + "Transport Error: Unknown transport type: " + type);
                        continue;
                }

                transportations[count++] = t;

            } catch (InvalidTransportDataException e) {
                ErrorLogger.log("Invalid Transportation Exception",
                        "Record number " + recordNumber + " in transports file. " + e.getMessage());
            } catch (NumberFormatException e) {
                ErrorLogger.log("Invalid Transportation Exception",
                        "Record number " + recordNumber + " in transports file. Bad numeric value: " + e.getMessage());
            }

            if (count >= transportations.length) break;
        }

        scanner.close();
        System.out.println("[TransportFileManager] Loaded " + count + " transport(s) from " + filePath);
        return count;
    }
}
