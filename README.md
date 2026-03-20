# SmartTravel Pro — Assignment 2
**COMP249 Winter 2026 | Written by Benjamin Senay | 40341705**

---

## Project Structure

```
A2-SmartTravelDataManagement/
├── src/
│   ├── client/          Client.java
│   ├── driver/          SmartTravelDriver.java
│   ├── exceptions/      6 exception classes
│   ├── persistence/     4 file managers + ErrorLogger
│   ├── service/         SmartTravelService.java
│   ├── travel/          Trip, Transportation (abstract), Flight, Train, Bus,
│   │                    Accommodation (abstract), Hotel, Hostel
│   └── visualization/   TripChartGenerator.java, DashboardGenerator.java
├── output/
│   ├── data/            clients.csv, trips.csv, transports.csv, accommodations.csv
│   ├── charts/          (generated PNGs go here)
│   ├── dashboard/       dashboard.html + styles.css
│   └── logs/            errors.txt (generated on load)
└── lib/
    ├── jfreechart-1.5.6.jar
    └── jcommon-1.0.24.jar
```

---

## Setup (Eclipse)

1. Create a new Java project and copy `src/` into it.
2. Add `lib/jfreechart-1.5.6.jar` and `lib/jcommon-1.0.24.jar` to the build path
   (Right-click project → Build Path → Add External JARs).
3. Copy the entire `output/` folder into your project root (same level as `src/`).
4. Set the run working directory to the project root so relative paths like
   `output/data/clients.csv` resolve correctly.

---

## Running

Run `driver.SmartTravelDriver` as the main class.

### Menu Options

| Option | Description |
|--------|-------------|
| 1 | Client Management (add/edit/delete/list) |
| 2 | Trip Management (add/edit/delete/list/filter by client) |
| 3 | Transportation Management |
| 4 | Accommodation Management |
| 5 | Additional Operations (most expensive, deep copy, etc.) |
| 6 | Generate Charts (bar/pie/line saved to output/charts/) |
| 7 | List All Data Summary |
| **8** | **Load All Data from output/data/*.csv** |
| **9** | **Save All Data to output/data/*.csv** |
| **10** | **Predefined Scenario (triggers all 6 exceptions)** |
| **11** | **Generate Dashboard (HTML + charts, auto-opens in browser)** |
| 0 | Exit |

### Recommended First Run
1. Choose **8** to load the provided sample CSV files.
2. Choose **7** to see all loaded data.
3. Choose **11** to generate the dashboard.
4. Choose **10** to see all exceptions triggered live.

---

## Exception Classes (exceptions package)

| Class | Type | Trigger |
|-------|------|---------|
| `InvalidClientDataException` | Checked | Empty name, bad email format, length violations |
| `InvalidTripDataException` | Checked | Price < $100, duration < 1 or > 20, bad trip ID format |
| `InvalidTransportDataException` | Checked | Negative luggage, bus with 0 stops, unknown type |
| `InvalidAccommodationDataException` | Checked | Price ≤ 0, stars out of 1-5, hostel > $150/night |
| `EntityNotFoundException` | Checked | ID not found in any array |
| `DuplicateEmailException` | **Unchecked** | Email already belongs to another client |

---

## CSV Formats (output/data/)

```
clients.csv:        ClientID;firstName;lastName;email
transports.csv:     FLIGHT|TRAIN|BUS;ID;company;departure;arrival;price;extra
accommodations.csv: HOTEL|HOSTEL;ID;name;location;pricePerNight;extra
trips.csv:          TripID;ClientID;AccommodationID;TransportID;Destination;Days;BasePrice
```

Load errors are written to `output/logs/errors.txt`.
