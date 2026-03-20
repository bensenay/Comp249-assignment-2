//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package service;

import client.Client;
import travel.Trip;
import travel.Transportation;
import travel.Accommodation;
import exceptions.DuplicateEmailException;
import exceptions.EntityNotFoundException;
import exceptions.InvalidClientDataException;
import exceptions.InvalidTripDataException;
import persistence.ClientFileManager;
import persistence.TransportFileManager;
import persistence.AccommodationFileManager;
import persistence.TripFileManager;
import persistence.ErrorLogger;

import java.io.IOException;

// SmartTravelService — the brain of the whole operation.
// Maintains 4 partially-filled arrays (clients, trips, accommodations, transportations),
// handles all business logic (adding, finding, validating), and coordinates the file managers.
//
// Why a service class? It separates business logic from the UI (Driver) and persistence (file managers),
// which is the whole point of "separation of concerns" in OOP.
public class SmartTravelService {

    // capacity constants — spec says these exact sizes
    private static final int MAX_CLIENTS        = 100;
    private static final int MAX_TRIPS          = 200;
    private static final int MAX_ACCOMMODATIONS = 50;
    private static final int MAX_TRANSPORTATIONS= 50;

    // the 4 core arrays — partially filled, indexed 0..count
    private Client[]        clients;
    private Trip[]          trips;
    private Accommodation[] accommodations;
    private Transportation[]transportations;

    // current valid element count for each array
    private int clientCount;
    private int tripCount;
    private int accomCount;
    private int transportCount;

    // ---------- constructor ----------

    public SmartTravelService() {
        clients        = new Client[MAX_CLIENTS];
        trips          = new Trip[MAX_TRIPS];
        accommodations = new Accommodation[MAX_ACCOMMODATIONS];
        transportations= new Transportation[MAX_TRANSPORTATIONS];
        clientCount    = 0;
        tripCount      = 0;
        accomCount     = 0;
        transportCount = 0;
    }

    // ---------- add methods ----------

    // adds a new client; throws DuplicateEmailException (unchecked) if the email already exists
    public void addClient(Client client) {
        if (clientCount >= MAX_CLIENTS) {
            System.out.println("Client array is full — cannot add more clients.");
            return;
        }
        // email uniqueness check — duplicate emails are not allowed
        if (emailExists(client.getEmail())) {
            throw new DuplicateEmailException(
                    "Duplicate email: a client with email '" + client.getEmail() + "' already exists.");
        }
        clients[clientCount++] = client;
    }

    // adds a new trip; tracks the cost against the client's amountSpent
    public void addTrip(Trip trip) {
        if (tripCount >= MAX_TRIPS) {
            System.out.println("Trip array is full — cannot add more trips.");
            return;
        }
        trips[tripCount++] = trip;
        // update the client's running total if the trip has a resolved client reference
        if (trip.getClient() != null) {
            trip.getClient().addSpent(calculateTripTotal(tripCount - 1));
        }
    }

    // adds a transportation to the array
    public void addTransportation(Transportation t) {
        if (transportCount >= MAX_TRANSPORTATIONS) {
            System.out.println("Transportation array is full.");
            return;
        }
        transportations[transportCount++] = t;
    }

    // adds an accommodation to the array
    public void addAccommodation(Accommodation a) {
        if (accomCount >= MAX_ACCOMMODATIONS) {
            System.out.println("Accommodation array is full.");
            return;
        }
        accommodations[accomCount++] = a;
    }

    // ---------- remove methods (used by menu) ----------

    // removes client at index i by left-shifting everything after it
    public boolean removeClient(int index) {
        if (index < 0 || index >= clientCount) return false;
        for (int j = index; j < clientCount - 1; j++)
            clients[j] = clients[j + 1];
        clients[--clientCount] = null;
        return true;
    }

    public boolean removeTrip(int index) {
        if (index < 0 || index >= tripCount) return false;
        for (int j = index; j < tripCount - 1; j++)
            trips[j] = trips[j + 1];
        trips[--tripCount] = null;
        return true;
    }

    public boolean removeTransportation(int index) {
        if (index < 0 || index >= transportCount) return false;
        for (int j = index; j < transportCount - 1; j++)
            transportations[j] = transportations[j + 1];
        transportations[--transportCount] = null;
        return true;
    }

    public boolean removeAccommodation(int index) {
        if (index < 0 || index >= accomCount) return false;
        for (int j = index; j < accomCount - 1; j++)
            accommodations[j] = accommodations[j + 1];
        accommodations[--accomCount] = null;
        return true;
    }

    // ---------- search / find methods ----------

    // returns true if a client with this email already exists in the array
    public boolean emailExists(String email) {
        for (int i = 0; i < clientCount; i++) {
            if (clients[i] != null && clients[i].getEmail().equalsIgnoreCase(email))
                return true;
        }
        return false;
    }

    // returns true if a client with this ID exists
    public boolean clientExists(String clientId) {
        for (int i = 0; i < clientCount; i++) {
            if (clients[i] != null && clients[i].getClientId().equals(clientId))
                return true;
        }
        return false;
    }

    // finds a client by ID — throws EntityNotFoundException if not found (spec requirement)
    public Client findClientById(String clientId) throws EntityNotFoundException {
        for (int i = 0; i < clientCount; i++) {
            if (clients[i] != null && clients[i].getClientId().equals(clientId))
                return clients[i];
        }
        throw new EntityNotFoundException("Client not found: " + clientId);
    }

    // finds the array index of a client by ID, or -1 if not found
    public int findClientIndex(String clientId) {
        for (int i = 0; i < clientCount; i++) {
            if (clients[i] != null && clients[i].getClientId().equals(clientId))
                return i;
        }
        return -1;
    }

    // finds a transportation by ID — throws EntityNotFoundException if not found
    public Transportation findTransportById(String id) throws EntityNotFoundException {
        for (int i = 0; i < transportCount; i++) {
            if (transportations[i] != null && transportations[i].getTransportationId().equals(id))
                return transportations[i];
        }
        throw new EntityNotFoundException("Transportation not found: " + id);
    }

    public int findTransportIndex(String id) {
        for (int i = 0; i < transportCount; i++) {
            if (transportations[i] != null && transportations[i].getTransportationId().equals(id))
                return i;
        }
        return -1;
    }

    // finds an accommodation by ID — throws EntityNotFoundException if not found
    public Accommodation findAccomById(String id) throws EntityNotFoundException {
        for (int i = 0; i < accomCount; i++) {
            if (accommodations[i] != null && accommodations[i].getAccommodationId().equals(id))
                return accommodations[i];
        }
        throw new EntityNotFoundException("Accommodation not found: " + id);
    }

    public int findAccomIndex(String id) {
        for (int i = 0; i < accomCount; i++) {
            if (accommodations[i] != null && accommodations[i].getAccommodationId().equals(id))
                return i;
        }
        return -1;
    }

    public int findTripIndex(String tripId) {
        for (int i = 0; i < tripCount; i++) {
            if (trips[i] != null && trips[i].getTripId().equals(tripId))
                return i;
        }
        return -1;
    }

    // ---------- cost calculation ----------

    // calculates total cost for a trip at index i using polymorphism (transport + accom + base)
    public double calculateTripTotal(int index) {
        if (index < 0 || index >= tripCount || trips[index] == null) return 0.0;
        return trips[index].calculateTotalCost();
    }

    // ---------- data summary ----------

    // prints a readable summary of all 4 arrays — used by menu option 7
    public void listAllData() {
        System.out.println("\n========== ALL DATA SUMMARY ==========");

        System.out.println("\n--- Clients (" + clientCount + ") ---");
        for (int i = 0; i < clientCount; i++) {
            if (clients[i] != null) System.out.println("  " + clients[i]);
        }

        System.out.println("\n--- Transportations (" + transportCount + ") ---");
        for (int i = 0; i < transportCount; i++) {
            if (transportations[i] != null) System.out.println("  " + transportations[i]);
        }

        System.out.println("\n--- Accommodations (" + accomCount + ") ---");
        for (int i = 0; i < accomCount; i++) {
            if (accommodations[i] != null) System.out.println("  " + accommodations[i]);
        }

        System.out.println("\n--- Trips (" + tripCount + ") ---");
        for (int i = 0; i < tripCount; i++) {
            if (trips[i] != null)
                System.out.println("  " + trips[i]
                        + " | Total: $" + String.format("%.2f", calculateTripTotal(i)));
        }

        System.out.println("\n========================================");
    }

    // ---------- persistence — load all data ----------

    // loads all 4 CSV files from the given directory. 
    // IMPORTANT: clients/transports/accom must be loaded BEFORE trips
    // because the trip loader needs them to resolve ID references.
    // Resets amountSpent on all clients first to avoid double-counting.
    public void loadAllData(String dataDir) throws IOException {
        // reset everything before loading — we're replacing the current in-memory state
        clients        = new Client[MAX_CLIENTS];
        trips          = new Trip[MAX_TRIPS];
        accommodations = new Accommodation[MAX_ACCOMMODATIONS];
        transportations= new Transportation[MAX_TRANSPORTATIONS];
        clientCount = tripCount = accomCount = transportCount = 0;

        // start collecting errors for this batch
        ErrorLogger.startBatch(dataDir);

        // load order matters: clients first so trip loader can validate clientIDs
        clientCount    = ClientFileManager.loadClients(clients, dataDir + "clients.csv");
        transportCount = TransportFileManager.loadTransportations(transportations, dataDir + "transports.csv");
        accomCount     = AccommodationFileManager.loadAccommodations(accommodations, dataDir + "accommodations.csv");

        // trips loaded last — needs all 3 above already in memory
        tripCount = TripFileManager.loadTrips(
                trips, dataDir + "trips.csv",
                clients, clientCount,
                transportations, transportCount,
                accommodations, accomCount);

        // write all collected errors to errors.txt
        ErrorLogger.flush();

        System.out.println("\n[SmartTravelService] Load complete. "
                + clientCount + " clients, " + transportCount + " transports, "
                + accomCount + " accommodations, " + tripCount + " trips.");
    }

    // ---------- persistence — save all data ----------

    // saves all 4 arrays to their respective CSV files in the given directory
    public void saveAllData(String dataDir) throws IOException {
        new java.io.File(dataDir).mkdirs(); // make sure the directory exists

        ClientFileManager.saveClients(clients, clientCount, dataDir + "clients.csv");
        TransportFileManager.saveTransportations(transportations, transportCount, dataDir + "transports.csv");
        AccommodationFileManager.saveAccommodations(accommodations, accomCount, dataDir + "accommodations.csv");
        TripFileManager.saveTrips(trips, tripCount, dataDir + "trips.csv");

        System.out.println("[SmartTravelService] All data saved to " + dataDir);
    }

    // ---------- getters for counts and array access ----------

    public int getClientCount()    { return clientCount; }
    public int getTripCount()      { return tripCount; }
    public int getAccomCount()     { return accomCount; }
    public int getTransportCount() { return transportCount; }

    public Client getClient(int i)               { return clients[i]; }
    public Trip getTrip(int i)                   { return trips[i]; }
    public Accommodation getAccom(int i)          { return accommodations[i]; }
    public Transportation getTransport(int i)     { return transportations[i]; }

    // returns the full arrays — needed by dashboard/chart generators
    public Client[]         getAllClients()        { return clients; }
    public Trip[]           getAllTrips()          { return trips; }
    public Accommodation[]  getAllAccommodations() { return accommodations; }
    public Transportation[] getAllTransportations(){ return transportations; }
}
