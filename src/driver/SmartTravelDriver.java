//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

// SmartTravelDriver — the main entry point for the SmartTravel A2 application.
// Keeps all A1 menus (1-6) exactly as they were, and adds menus 7-11 for A2.
// All heavy lifting is delegated to SmartTravelService; this class just handles I/O.

package driver;

import java.util.Scanner;
import java.io.IOException;

import client.Client;
import travel.Accommodation;
import travel.Hotel;
import travel.Hostel;
import travel.Train;
import travel.Transportation;
import travel.Bus;
import travel.Flight;
import travel.Trip;
import service.SmartTravelService;
import visualization.DashboardGenerator;
import exceptions.DuplicateEmailException;
import exceptions.EntityNotFoundException;
import exceptions.InvalidClientDataException;
import exceptions.InvalidTripDataException;
import exceptions.InvalidTransportDataException;
import exceptions.InvalidAccommodationDataException;

public class SmartTravelDriver {

    // data directory paths — fixed names as specified in the assignment
    private static final String DATA_DIR   = "output/data/";
    private static final String OUTPUT_DIR = "output/data/";

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("  Welcome to SmartTravel Pro A2 - by Benjamin Senay");
        System.out.println("=====================================================");

        // SmartTravelService holds all 4 arrays and business logic
        SmartTravelService service = new SmartTravelService();
        Scanner scanner = new Scanner(System.in);

        runMenu(scanner, service);

        System.out.println("\nThank you for using SmartTravel Pro. Goodbye!");
        scanner.close();
    }

    // ---------- main menu ----------

    private static void printMainMenu() {
        System.out.println("\n+=+=+=+=+=+=+=+=+ MAIN MENU +=+=+=+=+=+=+=+=+");
        System.out.println("   (1)  Client Management");
        System.out.println("   (2)  Trip Management");
        System.out.println("   (3)  Transportation Management");
        System.out.println("   (4)  Accommodation Management");
        System.out.println("   (5)  Additional Operations");
        System.out.println("   (6)  Show Visualizations");
        System.out.println("   (7)  List All Data Summary");
        System.out.println("   (8)  Load All Data (output/data/*.csv)");
        System.out.println("   (9)  Save All Data (output/data/*.csv)");
        System.out.println("   (10) Run Predefined Scenario");
        System.out.println("   (11) Generate Dashboard");
        System.out.println("   (0)  Exit");
        System.out.println("+=+=+=+=+=+=+=+=++=+=+=+=+=+=+=+=++=+=+=+=+=+=+");
        System.out.print("Enter your choice: ");
    }

    private static void runMenu(Scanner scanner, SmartTravelService service) {
        boolean menuLoop = true;

        while (menuLoop) {
            printMainMenu();
            int choice = readInt(scanner);

            switch (choice) {
                case 0:
                    System.out.println("Program terminated successfully. Goodbye!");
                    menuLoop = false;
                    break;

                // ---- A1 menus (kept exactly as they were) ----
                case 1: handleClientManagement(scanner, service);    break;
                case 2: handleTripManagement(scanner, service);      break;
                case 3: handleTransportManagement(scanner, service); break;
                case 4: handleAccomManagement(scanner, service);     break;
                case 5: handleAdditionalOps(scanner, service);       break;
                case 6: handleVisualizations(service);               break;

                // ---- A2 new menus ----
                case 7:  handleListAllData(service);                 break;
                case 8:  handleLoadAllData(service);                 break;
                case 9:  handleSaveAllData(service);                 break;
                case 10: handlePredefinedScenario(service);          break;
                case 11: handleGenerateDashboard(service);           break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ==========================================================================
    // CASE 1: CLIENT MANAGEMENT (A1, unchanged)
    // ==========================================================================

    private static void handleClientManagement(Scanner scanner, SmartTravelService service) {
        System.out.println("\n--- Client Management ---");
        System.out.println("1) Add Client");
        System.out.println("2) Edit Client");
        System.out.println("3) Delete Client");
        System.out.println("4) List All Clients");
        System.out.print("Enter your choice: ");
        int choice = readInt(scanner);

        switch (choice) {
            case 1:
                // add a new client; validation is done inside the Client constructor
                System.out.print("Enter first name: ");
                String fn = scanner.next();
                System.out.print("Enter last name: ");
                String ln = scanner.next();
                System.out.print("Enter email: ");
                String em = scanner.next();
                try {
                    Client newClient = new Client(fn, ln, em);
                    service.addClient(newClient); // throws DuplicateEmailException if duplicate
                    System.out.println("Added: " + newClient);
                } catch (InvalidClientDataException e) {
                    System.out.println("Validation error: " + e.getMessage());
                } catch (DuplicateEmailException e) {
                    System.out.println("Duplicate email: " + e.getMessage());
                }
                break;

            case 2:
                // edit an existing client's attributes using setters (all validated)
                System.out.print("Enter client ID to edit: ");
                String editId = scanner.next();
                int editIdx = service.findClientIndex(editId);
                if (editIdx == -1) {
                    System.out.println("Client not found: " + editId);
                    break;
                }
                Client editClient = service.getClient(editIdx);
                System.out.println("Found: " + editClient);
                System.out.println("1) First Name  2) Last Name  3) Email");
                System.out.print("Choice: ");
                int editField = readInt(scanner);
                try {
                    switch (editField) {
                        case 1:
                            System.out.print("New first name: ");
                            editClient.setFirstName(scanner.next());
                            break;
                        case 2:
                            System.out.print("New last name: ");
                            editClient.setLastName(scanner.next());
                            break;
                        case 3:
                            System.out.print("New email: ");
                            String newEmail = scanner.next();
                            // make sure nobody else is already using this email
                            if (service.emailExists(newEmail) && !newEmail.equalsIgnoreCase(editClient.getEmail()))
                                throw new DuplicateEmailException("Email already in use: " + newEmail);
                            editClient.setEmail(newEmail);
                            break;
                        default:
                            System.out.println("Invalid field choice.");
                    }
                    System.out.println("Updated: " + editClient);
                } catch (InvalidClientDataException e) {
                    System.out.println("Validation error: " + e.getMessage());
                } catch (DuplicateEmailException e) {
                    System.out.println("Duplicate email: " + e.getMessage());
                }
                break;

            case 3:
                // delete by ID — left-shift remaining elements
                System.out.print("Enter client ID to delete: ");
                String delId = scanner.next();
                int delIdx = service.findClientIndex(delId);
                if (delIdx == -1) {
                    System.out.println("Client not found: " + delId);
                } else {
                    service.removeClient(delIdx);
                    System.out.println("Client deleted successfully.");
                }
                break;

            case 4:
                // just print all clients
                System.out.println("--- All Clients (" + service.getClientCount() + ") ---");
                for (int i = 0; i < service.getClientCount(); i++)
                    System.out.println("  #" + (i + 1) + " " + service.getClient(i));
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    // ==========================================================================
    // CASE 2: TRIP MANAGEMENT (A1, unchanged)
    // ==========================================================================

    private static void handleTripManagement(Scanner scanner, SmartTravelService service) {
        System.out.println("\n--- Trip Management ---");
        System.out.println("1) Add Trip");
        System.out.println("2) Edit Trip");
        System.out.println("3) Delete Trip");
        System.out.println("4) List All Trips");
        System.out.println("5) List Trips for a Specific Client");
        System.out.print("Enter your choice: ");
        int choice = readInt(scanner);

        switch (choice) {
            case 1:
                // create a new trip — client ID is validated, transport/accom are optional
                System.out.print("Destination: ");
                String dest = scanner.next();
                System.out.print("Duration (days): ");
                int days = readInt(scanner);
                System.out.print("Base price: ");
                double price = readDouble(scanner);
                System.out.print("Client ID: ");
                String cId = scanner.next();

                try {
                    Client c = service.findClientById(cId); // throws EntityNotFoundException if missing
                    // transport and accommodation are optional; user can skip by entering 'none'
                    System.out.print("Transport ID (or 'none'): ");
                    String tId = scanner.next();
                    Transportation t = null;
                    if (!tId.equalsIgnoreCase("none")) {
                        t = service.findTransportById(tId);
                    }
                    System.out.print("Accommodation ID (or 'none'): ");
                    String aId = scanner.next();
                    Accommodation a = null;
                    if (!aId.equalsIgnoreCase("none")) {
                        a = service.findAccomById(aId);
                    }

                    Trip newTrip = new Trip(dest, days, price, c, t, a);
                    service.addTrip(newTrip);
                    System.out.println("Added: " + newTrip);

                } catch (EntityNotFoundException e) {
                    System.out.println("Entity not found: " + e.getMessage());
                } catch (InvalidTripDataException e) {
                    System.out.println("Invalid trip data: " + e.getMessage());
                }
                break;

            case 2:
                // edit trip — only basic fields shown; for transport/accom, user must delete+recreate
                System.out.print("Enter trip ID to edit: ");
                String editTripId = scanner.next();
                int idx = service.findTripIndex(editTripId);
                if (idx == -1) {
                    System.out.println("Trip not found: " + editTripId);
                    break;
                }
                Trip editTrip = service.getTrip(idx);
                System.out.println("Found: " + editTrip);
                System.out.println("1) Destination  2) Duration  3) Base Price");
                System.out.print("Choice: ");
                int ef = readInt(scanner);
                switch (ef) {
                    case 1:
                        System.out.print("New destination: ");
                        editTrip.setDestination(scanner.next());
                        break;
                    case 2:
                        System.out.print("New duration (days): ");
                        editTrip.setDurationInDays(readInt(scanner));
                        break;
                    case 3:
                        System.out.print("New base price: ");
                        editTrip.setBasePrice(readDouble(scanner));
                        break;
                    default:
                        System.out.println("Invalid field.");
                }
                System.out.println("Updated: " + editTrip);
                break;

            case 3:
                // delete a trip by ID
                System.out.print("Trip ID to delete: ");
                String delTripId = scanner.next();
                int delTripIdx = service.findTripIndex(delTripId);
                if (delTripIdx == -1) {
                    System.out.println("Trip not found: " + delTripId);
                } else {
                    service.removeTrip(delTripIdx);
                    System.out.println("Trip deleted.");
                }
                break;

            case 4:
                // list every trip with its total cost
                System.out.println("--- All Trips (" + service.getTripCount() + ") ---");
                for (int i = 0; i < service.getTripCount(); i++)
                    System.out.println("  #" + (i + 1) + " " + service.getTrip(i));
                break;

            case 5:
                // filter trips by client ID
                System.out.print("Client ID: ");
                String searchId = scanner.next();
                System.out.println("--- Trips for " + searchId + " ---");
                int found = 0;
                for (int i = 0; i < service.getTripCount(); i++) {
                    if (service.getTrip(i).getClientId().equals(searchId)) {
                        System.out.println("  " + service.getTrip(i));
                        found++;
                    }
                }
                if (found == 0) System.out.println("No trips found for client " + searchId + ".");
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    // ==========================================================================
    // CASE 3: TRANSPORTATION MANAGEMENT (A1, unchanged)
    // ==========================================================================

    private static void handleTransportManagement(Scanner scanner, SmartTravelService service) {
        System.out.println("\n--- Transportation Management ---");
        System.out.println("1) Add Transportation");
        System.out.println("2) Delete Transportation");
        System.out.println("3) List All Transportations");
        System.out.print("Enter your choice: ");
        int choice = readInt(scanner);

        switch (choice) {
            case 1:
                // ask user for type then collect the right fields for that type
                System.out.print("Type (flight/train/bus): ");
                String type = scanner.next().toLowerCase();
                try {
                    Transportation newT = null;
                    switch (type) {
                        case "flight":
                            System.out.print("Airline name: ");      String airline = scanner.next();
                            System.out.print("Luggage (kg): ");       double luggage  = readDouble(scanner);
                            System.out.print("Company name: ");       String fComp    = scanner.next();
                            System.out.print("Departure city: ");     String fDep     = scanner.next();
                            System.out.print("Arrival city: ");       String fArr     = scanner.next();
                            System.out.print("Ticket price: ");       double fPrice   = readDouble(scanner);
                            newT = new Flight(airline, luggage, fComp, fDep, fArr, fPrice);
                            break;
                        case "train":
                            System.out.print("Train type: ");         String tType  = scanner.next();
                            System.out.print("Seat class: ");         String tClass = scanner.next();
                            System.out.print("Company name: ");       String tComp  = scanner.next();
                            System.out.print("Departure city: ");     String tDep   = scanner.next();
                            System.out.print("Arrival city: ");       String tArr   = scanner.next();
                            System.out.print("Fare: ");               double tFare  = readDouble(scanner);
                            newT = new Train(tType, tClass, tComp, tDep, tArr, tFare);
                            break;
                        case "bus":
                            System.out.print("Bus company: ");        String bComp  = scanner.next();
                            System.out.print("Number of stops: ");    int bStops    = readInt(scanner);
                            System.out.print("Company name: ");       String bName  = scanner.next();
                            System.out.print("Departure city: ");     String bDep   = scanner.next();
                            System.out.print("Arrival city: ");       String bArr   = scanner.next();
                            System.out.print("Base fare: ");          double bFare  = readDouble(scanner);
                            newT = new Bus(bComp, bStops, bName, bDep, bArr, bFare);
                            break;
                        default:
                            System.out.println("Unknown type: " + type);
                    }
                    if (newT != null) {
                        service.addTransportation(newT);
                        System.out.println("Added: " + newT);
                    }
                } catch (InvalidTransportDataException e) {
                    System.out.println("Invalid transport data: " + e.getMessage());
                }
                break;

            case 2:
                // delete by ID
                System.out.print("Transportation ID to delete: ");
                String delTId = scanner.next();
                int delTIdx = service.findTransportIndex(delTId);
                if (delTIdx == -1) {
                    System.out.println("Transportation not found: " + delTId);
                } else {
                    service.removeTransportation(delTIdx);
                    System.out.println("Transportation deleted.");
                }
                break;

            case 3:
                // list all transportations grouped by type
                System.out.print("Type to list (flight/train/bus/all): ");
                String filterType = scanner.next().toLowerCase();
                System.out.println("--- Transportations ---");
                int tCount = 0;
                for (int i = 0; i < service.getTransportCount(); i++) {
                    Transportation t = service.getTransport(i);
                    if (filterType.equals("all")
                            || (filterType.equals("flight") && t instanceof Flight)
                            || (filterType.equals("train")  && t instanceof Train)
                            || (filterType.equals("bus")    && t instanceof Bus)) {
                        System.out.println("  " + t);
                        tCount++;
                    }
                }
                if (tCount == 0) System.out.println("No transportations found for type: " + filterType);
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    // ==========================================================================
    // CASE 4: ACCOMMODATION MANAGEMENT (A1, unchanged)
    // ==========================================================================

    private static void handleAccomManagement(Scanner scanner, SmartTravelService service) {
        System.out.println("\n--- Accommodation Management ---");
        System.out.println("1) Add Accommodation");
        System.out.println("2) Delete Accommodation");
        System.out.println("3) List Accommodations by Type");
        System.out.print("Enter your choice: ");
        int choice = readInt(scanner);

        switch (choice) {
            case 1:
                System.out.print("Type (hotel/hostel): ");
                String aType = scanner.next().toLowerCase();
                System.out.print("Name: ");          String aName  = scanner.next();
                System.out.print("Location: ");      String aLoc   = scanner.next();
                System.out.print("Price/night: ");   double aPrice = readDouble(scanner);
                try {
                    Accommodation newA = null;
                    switch (aType) {
                        case "hotel":
                            System.out.print("Stars (1-5): ");
                            int stars = readInt(scanner);
                            newA = new Hotel(aName, aLoc, aPrice, stars);
                            break;
                        case "hostel":
                            System.out.print("Beds per room: ");
                            int beds = readInt(scanner);
                            newA = new Hostel(aName, aLoc, aPrice, beds);
                            break;
                        default:
                            System.out.println("Unknown type: " + aType);
                    }
                    if (newA != null) {
                        service.addAccommodation(newA);
                        System.out.println("Added: " + newA);
                    }
                } catch (InvalidAccommodationDataException e) {
                    System.out.println("Invalid accommodation data: " + e.getMessage());
                }
                break;

            case 2:
                System.out.print("Accommodation ID to delete: ");
                String delAId = scanner.next();
                int delAIdx = service.findAccomIndex(delAId);
                if (delAIdx == -1) {
                    System.out.println("Accommodation not found: " + delAId);
                } else {
                    service.removeAccommodation(delAIdx);
                    System.out.println("Accommodation deleted.");
                }
                break;

            case 3:
                System.out.print("Type to list (hotel/hostel/all): ");
                String filterA = scanner.next().toLowerCase();
                System.out.println("--- Accommodations ---");
                int aCount = 0;
                for (int i = 0; i < service.getAccomCount(); i++) {
                    Accommodation a = service.getAccom(i);
                    if (filterA.equals("all")
                            || (filterA.equals("hotel")  && a instanceof Hotel)
                            || (filterA.equals("hostel") && a instanceof Hostel)) {
                        System.out.println("  " + a);
                        aCount++;
                    }
                }
                if (aCount == 0) System.out.println("No accommodations found for type: " + filterA);
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    // ==========================================================================
    // CASE 5: ADDITIONAL OPERATIONS (A1, unchanged)
    // ==========================================================================

    private static void handleAdditionalOps(Scanner scanner, SmartTravelService service) {
        System.out.println("\n--- Additional Operations ---");
        System.out.println("1) Most Expensive Trip");
        System.out.println("2) Total Cost of a Specific Trip");
        System.out.println("3) Deep Copy of Transportation Array");
        System.out.println("4) Deep Copy of Accommodation Array");
        System.out.print("Enter your choice: ");
        int choice = readInt(scanner);

        switch (choice) {
            case 1:
                // find and print the most expensive trip by scanning all totals
                if (service.getTripCount() == 0) {
                    System.out.println("No trips available.");
                    break;
                }
                int maxIdx = 0;
                for (int i = 1; i < service.getTripCount(); i++) {
                    if (service.calculateTripTotal(i) > service.calculateTripTotal(maxIdx))
                        maxIdx = i;
                }
                System.out.println("Most expensive trip: " + service.getTrip(maxIdx));
                System.out.printf("Total cost: $%.2f%n", service.calculateTripTotal(maxIdx));
                break;

            case 2:
                // print cost breakdown for a specific trip
                System.out.print("Enter trip ID: ");
                String costTripId = scanner.next();
                int costIdx = service.findTripIndex(costTripId);
                if (costIdx == -1) {
                    System.out.println("Trip not found: " + costTripId);
                } else {
                    System.out.printf("Total cost of %s: $%.2f%n",
                            costTripId, service.calculateTripTotal(costIdx));
                }
                break;

            case 3:
                // demonstrates deep copy of the transportation array using each subclass's copy() method
                Transportation[] allT = service.getAllTransportations();
                int tCnt = service.getTransportCount();
                Transportation[] tCopy = new Transportation[allT.length];
                for (int i = 0; i < tCnt; i++) {
                    if (allT[i] != null) tCopy[i] = allT[i].copy();
                }
                System.out.println("Deep copy of transportation array created (" + tCnt + " items).");
                // show that modifying the copy doesn't affect the original
                if (tCnt > 0 && tCopy[0] instanceof Flight) {
                    ((Flight) tCopy[0]).setAirlineName("MODIFIED AIRLINE");
                    System.out.println("Original[0]: " + allT[0]);
                    System.out.println("Copy[0]:     " + tCopy[0]);
                    System.out.println("(Original unchanged — deep copy confirmed!)");
                }
                break;

            case 4:
                // same idea for accommodations
                Accommodation[] allA = service.getAllAccommodations();
                int aCnt = service.getAccomCount();
                Accommodation[] aCopy = new Accommodation[allA.length];
                for (int i = 0; i < aCnt; i++) {
                    if (allA[i] != null) aCopy[i] = allA[i].copy();
                }
                System.out.println("Deep copy of accommodation array created (" + aCnt + " items).");
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    // ==========================================================================
    // CASE 6: VISUALIZATIONS (A1, unchanged)
    // ==========================================================================

    private static void handleVisualizations(SmartTravelService service) {
        System.out.println("\n--- Generating Charts ---");
        if (service.getTripCount() == 0) {
            System.out.println("No trips loaded — charts would be empty. Load data first (option 8).");
            return;
        }
        try {
            new java.io.File("output/charts").mkdirs();
            visualization.TripChartGenerator.generateCostBarChart(service);
            visualization.TripChartGenerator.generateDestinationPieChart(service);
            visualization.TripChartGenerator.generateDurationLineChart(service);
            System.out.println("All charts generated in output/charts/.");
        } catch (IOException e) {
            System.out.println("Error generating charts: " + e.getMessage());
        }
    }

    // ==========================================================================
    // CASE 7: LIST ALL DATA (A2 new)
    // ==========================================================================

    private static void handleListAllData(SmartTravelService service) {
        service.listAllData();
    }

    // ==========================================================================
    // CASE 8: LOAD ALL DATA (A2 new)
    // ==========================================================================

    private static void handleLoadAllData(SmartTravelService service) {
        System.out.println("\n--- Loading All Data from " + DATA_DIR + " ---");
        try {
            service.loadAllData(DATA_DIR);
            System.out.println("Load complete. Check output/logs/errors.txt for any issues.");
        } catch (IOException e) {
            System.out.println("Error during load: " + e.getMessage());
        }
    }

    // ==========================================================================
    // CASE 9: SAVE ALL DATA (A2 new)
    // ==========================================================================

    private static void handleSaveAllData(SmartTravelService service) {
        System.out.println("\n--- Saving All Data to " + OUTPUT_DIR + " ---");
        try {
            service.saveAllData(OUTPUT_DIR);
            System.out.println("Save complete.");
        } catch (IOException e) {
            System.out.println("Error during save: " + e.getMessage());
        }
    }

    // ==========================================================================
    // CASE 10: PREDEFINED SCENARIO (A2 new — demonstrates ALL exceptions)
    // ==========================================================================

    private static void handlePredefinedScenario(SmartTravelService service) {
        System.out.println("\n=== Running Predefined Scenario ===");
        System.out.println("This scenario creates valid data, then deliberately triggers");
        System.out.println("every exception class to demonstrate the validation system.\n");

        // ----------------------------------------
        // STEP 1: Create valid clients
        // ----------------------------------------
        System.out.println("--- Creating Valid Clients ---");
        try {
            Client c1 = new Client("John",   "Pork",  "jpork@gmail.com");
            Client c2 = new Client("Daquavious", "Williams", "dWilliams@gmail.com");
            Client c3 = new Client("Aiko",   "Tanaka", "aiko@japan.com");
            service.addClient(c1);
            service.addClient(c2);
            service.addClient(c3);
            System.out.println("Created: " + c1);
            System.out.println("Created: " + c2);
            System.out.println("Created: " + c3);
        } catch (InvalidClientDataException | DuplicateEmailException e) {
            System.out.println("Client error: " + e.getMessage());
        }

        // ----------------------------------------
        // STEP 2: Create valid transportations
        // ----------------------------------------
        System.out.println("\n--- Creating Valid Transportations ---");
        Flight f1 = null; Train tr1 = null; Bus b1 = null;
        try {
            f1  = new Flight("Air Canada",  23.0, "Air Canada",      "Montreal", "Paris",  1200.0);
            tr1 = new Train("TGV", "Economy", "SNCF",               "Paris",    "Lyon",    150.0);
            b1  = new Bus("Orleans Express", 2,   "Orleans Express", "Montreal", "Quebec",  100.0);
            service.addTransportation(f1);
            service.addTransportation(tr1);
            service.addTransportation(b1);
            System.out.println("Created: " + f1);
            System.out.println("Created: " + tr1);
            System.out.println("Created: " + b1);
        } catch (InvalidTransportDataException e) {
            System.out.println("Transport error: " + e.getMessage());
        }

        // ----------------------------------------
        // STEP 3: Create valid accommodations
        // ----------------------------------------
        System.out.println("\n--- Creating Valid Accommodations ---");
        Hotel h1 = null; Hostel hs1 = null;
        try {
            h1  = new Hotel("Hilton Paris",     "Paris", 220.0, 4);
            hs1 = new Hostel("Budget Paris",    "Paris",  80.0, 6);
            service.addAccommodation(h1);
            service.addAccommodation(hs1);
            System.out.println("Created: " + h1);
            System.out.println("Created: " + hs1);
        } catch (InvalidAccommodationDataException e) {
            System.out.println("Accommodation error: " + e.getMessage());
        }

        // ----------------------------------------
        // STEP 4: Create valid trips
        // ----------------------------------------
        System.out.println("\n--- Creating Valid Trips ---");
        try {
            Client c1Ref = service.getClient(service.findClientIndex("C1001") >= 0
                    ? service.findClientIndex("C1001") : 0);
            Trip t1 = new Trip("Paris", 5, 500.0, c1Ref, f1, h1);
            Trip t2 = new Trip("Lyon",  3, 250.0, service.getClient(1), tr1, hs1);
            Trip t3 = new Trip("Rome",  6, 650.0, service.getClient(2), f1, h1);
            service.addTrip(t1);
            service.addTrip(t2);
            service.addTrip(t3);
            System.out.println("Created: " + t1);
            System.out.println("Created: " + t2);
            System.out.println("Created: " + t3);
        } catch (InvalidTripDataException e) {
            System.out.println("Trip error: " + e.getMessage());
        }

        // ----------------------------------------
        // STEP 5: Demonstrate ALL exceptions
        // ----------------------------------------
        System.out.println("\n--- Exception Demonstrations ---");

        // InvalidClientDataException: empty name
        System.out.println("\n[1] InvalidClientDataException — empty first name:");
        try {
            new Client("", "Test", "test@test.com");
        } catch (InvalidClientDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidClientDataException: bad email
        System.out.println("\n[2] InvalidClientDataException — invalid email format:");
        try {
            new Client("Valid", "Name", "notanemail");
        } catch (InvalidClientDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // DuplicateEmailException: email already in system
        System.out.println("\n[3] DuplicateEmailException — duplicate email:");
        try {
            Client dup = new Client("John", "Duplicate", "jpork@gmail.com");
            service.addClient(dup); // this throws DuplicateEmailException
        } catch (InvalidClientDataException e) {
            System.out.println("  Client error: " + e.getMessage());
        } catch (DuplicateEmailException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidTransportDataException: negative luggage
        System.out.println("\n[4] InvalidTransportDataException — negative luggage:");
        try {
            new Flight("BadAir", -5.0, "BadAir", "A", "B", 500.0);
        } catch (InvalidTransportDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidTransportDataException: bus with 0 stops
        System.out.println("\n[5] InvalidTransportDataException — bus with 0 stops:");
        try {
            new Bus("NoBus", 0, "NoBus", "X", "Y", 50.0);
        } catch (InvalidTransportDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidAccommodationDataException: price <= 0
        System.out.println("\n[6] InvalidAccommodationDataException — price <= 0:");
        try {
            new Hotel("FreeHotel", "Nowhere", 0.0, 3);
        } catch (InvalidAccommodationDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidAccommodationDataException: stars out of range
        System.out.println("\n[7] InvalidAccommodationDataException — 6-star hotel:");
        try {
            new Hotel("TooFancyHotel", "Paris", 300.0, 6);
        } catch (InvalidAccommodationDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidAccommodationDataException: hostel over $150/night
        System.out.println("\n[8] InvalidAccommodationDataException — hostel over $150:");
        try {
            new Hostel("LuxuryHostel", "Paris", 200.0, 4);
        } catch (InvalidAccommodationDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidTripDataException: negative duration
        System.out.println("\n[9] InvalidTripDataException — negative duration:");
        try {
            new Trip("Madrid", -2, 500.0, service.getClient(0), null, null);
        } catch (InvalidTripDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidTripDataException: price below $100
        System.out.println("\n[10] InvalidTripDataException — base price below $100:");
        try {
            new Trip("Madrid", 3, 50.0, service.getClient(0), null, null);
        } catch (InvalidTripDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // InvalidTripDataException: bad trip ID format
        System.out.println("\n[11] InvalidTripDataException — invalid trip ID format (X6008):");
        try {
            new Trip("X6008", "LA", 5, 200.0, "C1001", "", "");
        } catch (InvalidTripDataException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // EntityNotFoundException: searching for an ID that doesn't exist
        System.out.println("\n[12] EntityNotFoundException — client ID not found:");
        try {
            service.findClientById("C9999");
        } catch (EntityNotFoundException e) {
            System.out.println("  Caught: " + e.getMessage());
        }

        // ----------------------------------------
        // STEP 6: Deep copy demonstration
        // ----------------------------------------
        System.out.println("\n--- Deep Copy Demonstration ---");
        Transportation[] allT = service.getAllTransportations();
        int tCnt = service.getTransportCount();
        Transportation[] tCopy = new Transportation[allT.length];
        for (int i = 0; i < tCnt; i++) {
            if (allT[i] != null) tCopy[i] = allT[i].copy();
        }
        if (tCnt > 0 && tCopy[0] instanceof Flight) {
            ((Flight) tCopy[0]).setAirlineName("MODIFIED AIRLINE");
            System.out.println("Original[0]: " + allT[0]);
            System.out.println("Copy[0]:     " + tCopy[0]);
            System.out.println("Original is unchanged — deep copy confirmed!");
        }

        System.out.println("\n=== Predefined Scenario Complete ===\n");
    }

    // ==========================================================================
    // CASE 11: GENERATE DASHBOARD (A2 new)
    // ==========================================================================

    private static void handleGenerateDashboard(SmartTravelService service) {
        System.out.println("\n--- Generating Dashboard ---");
        if (service.getTripCount() == 0) {
            System.out.println("No trip data to display. Load data first (option 8).");
            return;
        }
        try {
            DashboardGenerator.generateDashboard(service);
        } catch (IOException e) {
            System.out.println("Error generating dashboard: " + e.getMessage());
        }
    }

    // ==========================================================================
    // INPUT HELPERS — avoids repeated try/catch blocks across the menu methods
    // ==========================================================================

    // reads an int; re-prompts on invalid input instead of crashing
    private static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid integer: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    // reads a double; re-prompts on invalid input
    private static double readDouble(Scanner scanner) {
        while (!scanner.hasNextDouble()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }
        return scanner.nextDouble();
    }
}
