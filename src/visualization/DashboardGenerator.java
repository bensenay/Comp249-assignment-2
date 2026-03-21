//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package visualization;

/**
 * DashboardGenerator — generates a professional HTML dashboard for SmartTravel Pro (A2).
 *
 * What it does:
 *   1. Calls TripChartGenerator to produce 3 JFreeChart PNG files
 *   2. Writes a complete dashboard.html with client table, trip table, charts, and stats
 *   3. Copies styles.css into the dashboard directory
 *   4. Tries to auto-open the result in your default browser
 *
 * Usage: DashboardGenerator.generateDashboard(service);
 * Output: output/dashboard/dashboard.html + output/charts/*.png
 *
 * @author Benjamin Senay
 * @version Winter 2026 - A2
 */

import service.SmartTravelService;
import client.Client;
import travel.Trip;

import java.io.File;
import java.io.PrintWriter;
import java.io.IOException;

public class DashboardGenerator {

    /**
     * Main entry point — coordinates chart generation, HTML writing, and browser launch.
     *
     * @param service SmartTravelService with populated client/trip arrays
     * @throws IOException if any file I/O fails
     */
    public static void generateDashboard(SmartTravelService service) throws IOException {
        // make sure all output dirs exist before we start writing anything
        new File("output/charts").mkdirs();
        new File("output/dashboard").mkdirs();

        // 1. generate the 3 JFreeChart PNGs first (bar, pie, line)
        TripChartGenerator.generateCostBarChart(service);
        TripChartGenerator.generateDestinationPieChart(service);
        TripChartGenerator.generateDurationLineChart(service);

        // 2. write the actual HTML dashboard
        generateHTMLDashboard(service);

        // 3. copy styles.css into the dashboard directory so the HTML can find it
        copyStylesheet();

        // 4. try to pop it open in the default browser
        openInBrowser();

        System.out.println("Dashboard generated! Open output/dashboard/dashboard.html to view it.");
    }

    /**
     * Writes the complete dashboard.html file section by section.
     *
     * @param service the service holding all our data
     * @throws IOException if writing fails
     */
    private static void generateHTMLDashboard(SmartTravelService service) throws IOException {
        PrintWriter out = new PrintWriter("output/dashboard/dashboard.html");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("    <title>SmartTravel A2 Dashboard</title>");
        out.println("    <style>");
        out.println("@import url('https://fonts.googleapis.com/css2?family=Cinzel:wght@400;700&display=swap');");// just copy css from given file
        out.println("* { margin: 0; padding: 0; box-sizing: border-box; }");
        out.println("body { font-family: 'Bookman Old Style', Palatino, serif; line-height: 1.6; color: #2c3e50; background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%); min-height: 100vh; padding: 20px; }");
        out.println(".container { max-width: 1600px; margin: 0 auto; background: rgba(255,255,255,0.95); border-radius: 25px; box-shadow: 0 25px 60px rgba(0,0,0,0.2); overflow: hidden; }");
        out.println("header { background: linear-gradient(135deg, #2c3e50, #3498db); color: white; padding: 40px 30px; text-align: center; }");
        out.println("header h1 { font-family: 'Cinzel', serif; font-weight: 700; font-size: 3.5em; margin-bottom: 10px; letter-spacing: 2px; text-shadow: 3px 3px 8px rgba(0,0,0,0.5); }");
        out.println("header p { font-size: 1.4em; opacity: 0.95; font-style: italic; }");
        out.println(".data-section { font-size: 1.2em; padding: 40px 30px; margin: 30px; background: white; border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.08); }");
        out.println(".data-section h2 { font-family: 'Cinzel', serif; font-weight: 700; font-size: 2em; color: #2c3e50; margin-bottom: 25px; text-align: center; }");
        out.println("table { width: 60%; margin: 20px auto 0; border-collapse: collapse; border-radius: 15px; overflow: hidden; box-shadow: 0 10px 35px rgba(0,0,0,0.1); }");
        out.println("th { background: linear-gradient(135deg, #667eea, #764ba2); color: white; padding: 18px 20px; text-align: center; font-weight: 700; font-size: 1.4em; }");
        out.println("td { padding: 16px 20px; border-bottom: 1px solid #f1f3f4; text-align: center; }");
        out.println("tr:hover td { background: linear-gradient(90deg, #f8f9fa, #e9ecef); }");
        out.println("tr:nth-child(even) { background: #fafbfc; }");
        out.println(".charts-section { padding: 50px 30px; margin: 0 30px 40px; background: white; border-radius: 25px; box-shadow: 0 15px 50px rgba(0,0,0,0.1); text-align: center; }");
        out.println(".charts-section h2 { font-family: 'Cinzel', serif; font-size: 2.5em; color: #2c3e50; margin-bottom: 35px; }");
        out.println(".chart-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(420px, 1fr)); gap: 35px; margin-top: 30px; }");
        out.println(".chart-card { background: linear-gradient(135deg, #f8f9fa, #e9ecef); padding: 30px; border-radius: 25px; box-shadow: 0 20px 60px rgba(0,0,0,0.15); transition: all 0.3s ease; }");
        out.println(".chart-card:hover { transform: translateY(-10px); box-shadow: 0 30px 80px rgba(0,0,0,0.25); }");
        out.println(".chart-card img { max-width: 100%; height: auto; border-radius: 18px; box-shadow: 0 15px 45px rgba(0,0,0,0.2); }");
        out.println(".chart-card figcaption { margin-top: 20px; font-weight: 700; color: #495057; font-size: 1.3em; font-style: italic; }");
        out.println(".stats-section { padding: 50px 40px; background: linear-gradient(135deg, #667eea, #764ba2); color: white; text-align: center; margin: 0 30px 40px; border-radius: 25px; }");
        out.println(".stats-section h2 { font-family: 'Cinzel', serif; font-size: 2.5em; margin-bottom: 30px; text-shadow: 2px 2px 4px rgba(0,0,0,0.3); }");
        out.println(".stat-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 40px; }");
        out.println(".stat-item { background: rgba(255,255,255,0.15); padding: 30px; border-radius: 20px; }");
        out.println(".stat-label { font-size: 1.4em; opacity: 0.9; margin-bottom: 10px; font-weight: 900; display: block; color: #00FF00; }");
        out.println(".stat-value { font-size: 1.4em; font-weight: 700; color: #fff; text-shadow: 1px 1px 3px rgba(0,0,0,0.3); }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <div class='container'>");

        writeSummary(service, out);
        writeClientsTable(service, out);
        writeTripsTable(service, out);
        writeChartsSection(out);
        writeStats(service, out);

        out.println("    </div>");
        out.println("</body>");
        out.println("</html>");
        out.close();

        System.out.println("[Dashboard] HTML written to output/dashboard/dashboard.html");
    }

    /**
     * Writes the header section with the client and trip counts.
     */
    private static void writeSummary(SmartTravelService service, PrintWriter out) {
        out.println("        <header>");
        out.println("            <h1>SmartTravel Dashboard</h1>");
        out.println("            <p>A2: File I/O + Exceptions | "
                + service.getClientCount() + " Clients | " + service.getTripCount() + " Trips</p>");
        out.println("        </header>");
    }

    /**
     * Writes the Clients table with ID, name, email, and total spent.
     * Clients who spent over $3000 get their amount shown in red; others in green.
     */
    private static void writeClientsTable(SmartTravelService service, PrintWriter out) {
        out.println("        <section class='data-section'>");
        out.println("            <h2> Clients (" + service.getClientCount() + ")</h2>");
        out.println("            <table>");
        out.println("                <thead>");
        out.println("                    <tr><th>ID</th><th>Name</th><th>Email</th><th>Total Spent ($)</th></tr>");
        out.println("                </thead>");
        out.println("                <tbody>");

        for (int i = 0; i < service.getClientCount(); i++) {
            Client c     = service.getClient(i);
            double spent = c.getTotalSpent();
            // red = big spender (>$3000), green = normal spender
            String color = (spent > 3000) ? "#d32f2f" : "#388e3c";

            out.println("                    <tr>");
            out.println("                        <td><strong>" + c.getClientId() + "</strong></td>");
            out.println("                        <td>" + c.getFirstName() + " " + c.getLastName() + "</td>");
            out.println("                        <td>" + c.getEmail() + "</td>");
            out.println("                        <td style='font-weight: bold; color: " + color + ";'>"
                    + String.format("%,.2f", spent) + "</td>");
            out.println("                    </tr>");
        }

        out.println("                </tbody>");
        out.println("            </table>");
        out.println("        </section>");
    }

    /**
     * Writes the Trips table with ID, client, destination, duration, and total price.
     */
    private static void writeTripsTable(SmartTravelService service, PrintWriter out) {
        out.println("        <section class='data-section'>");
        out.println("            <h2> Trips (" + service.getTripCount() + ")</h2>");
        out.println("            <table>");
        out.println("                <thead>");
        out.println("                    <tr><th>ID</th><th>Client</th><th>Destination</th><th>Days</th><th>Price</th></tr>");
        out.println("                </thead>");
        out.println("                <tbody>");

        for (int i = 0; i < service.getTripCount(); i++) {
            Trip t = service.getTrip(i);
            out.println("                    <tr>");
            out.println("                        <td><strong>" + t.getTripId() + "</strong></td>");
            out.println("                        <td>" + t.getClientId() + "</td>");
            out.println("                        <td>" + t.getDestination() + "</td>");
            out.println("                        <td>" + t.getDurationInDays() + "</td>");
            out.println("                        <td>$" + String.format("%.2f", service.calculateTripTotal(i)) + "</td>");
            out.println("                    </tr>");
        }

        out.println("                </tbody>");
        out.println("            </table>");
        out.println("        </section>");
    }

    /**
     * Embeds the 3 JFreeChart PNGs in a responsive grid.
     * The image paths point to ../charts/ relative to the dashboard directory.
     */
    private static void writeChartsSection(PrintWriter out) {
        out.println("        <section class='charts-section'>");
        out.println("            <h2>Analytics (JFreeChart)</h2>");
        out.println("            <div class='chart-grid'>");
        out.println("                <figure class='chart-card'>");
        out.println("                    <img src='../charts/trip_cost_bar_chart.png' alt='Trip Costs' loading='lazy'>");
        out.println("                    <figcaption>Total Cost per Trip</figcaption>");
        out.println("                </figure>");
        out.println("                <figure class='chart-card'>");
        out.println("                    <img src='../charts/trips_per_destination_pie.png' alt='Destinations' loading='lazy'>");
        out.println("                    <figcaption>Trips per Destination</figcaption>");
        out.println("                </figure>");
        out.println("                <figure class='chart-card'>");
        out.println("                    <img src='../charts/trip_duration_line_chart.png' alt='Durations' loading='lazy'>");
        out.println("                    <figcaption>Trip Durations</figcaption>");
        out.println("                </figure>");
        out.println("            </div>");
        out.println("        </section>");
    }

    /**
     * Calculates and writes the quick stats section:
     * avg cost, avg duration, total revenue, and most visited destination.
     * These were the ADD CODE sections in the original provided file.
     */
    private static void writeStats(SmartTravelService service, PrintWriter out) {
        int tripCount = service.getTripCount();

        // nothing to show if there are no trips
        if (tripCount == 0) {
            out.println("        <section class='stats-section'>");
            out.println("            <h2>No Trip Data</h2>");
            out.println("        </section>");
            return;
        }

        // --- ADD CODE: calculate total revenue and average cost ---
        double totalRevenue = 0.0;
        for (int i = 0; i < tripCount; i++) {
            totalRevenue += service.calculateTripTotal(i);
        }
        double avgCost = totalRevenue / tripCount;

        // --- ADD CODE: calculate average duration ---
        double totalDays = 0.0;
        for (int i = 0; i < tripCount; i++) {
            totalDays += service.getTrip(i).getDurationInDays();
        }
        double avgDuration = totalDays / tripCount;

        // --- ADD CODE: find the most visited destination and how many trips went there ---
        String mostVisited = findMostVisitedDestination(service);
        int visitCount     = countDestinationVisits(service, mostVisited);

        // write the stats section HTML
        out.println("        <section class='stats-section'>");
        out.println("            <h2>Quick Stats (" + tripCount + " Trips)</h2>");
        out.println("            <div class='stat-grid'>");

        out.println("                <div class='stat-item'>");
        out.println("                    <span class='stat-label'>Avg Trip Cost</span>");
        out.println("                    <span class='stat-value'>$" + String.format("%,.0f", avgCost) + "</span>");
        out.println("                </div>");

        out.println("                <div class='stat-item'>");
        out.println("                    <span class='stat-label'>Avg Duration</span>");
        out.println("                    <span class='stat-value'>" + String.format("%.1f", avgDuration) + " days</span>");
        out.println("                </div>");

        out.println("                <div class='stat-item'>");
        out.println("                    <span class='stat-label'>Total Revenue</span>");
        out.println("                    <span class='stat-value'>$" + String.format("%,.0f", totalRevenue) + "</span>");
        out.println("                </div>");

        out.println("                <div class='stat-item'>");
        out.println("                    <span class='stat-label'>Most Visited</span>");
        out.println("                    <span class='stat-value'>" + mostVisited
                + "<br><small>(" + visitCount + " trips)</small></span>");
        out.println("                </div>");

        out.println("            </div>");
        out.println("        </section>");
    }

    // ---------- helper methods (ADD CODE sections from the provided file) ----------

    /**
     * Finds the destination with the most trips.
     * We scan all trips, collect unique destinations, then find the one with the highest count.
     */
    private static String findMostVisitedDestination(SmartTravelService service) {
        int count = service.getTripCount();
        if (count == 0) return "N/A";

        // collect unique destination names (no HashMap allowed — manual array)
        String[] destinations = new String[count];
        int destCount = 0;

        for (int i = 0; i < count; i++) {
            String dest = service.getTrip(i).getDestination();
            boolean alreadySeen = false;
            for (int j = 0; j < destCount; j++) {
                if (destinations[j].equals(dest)) {
                    alreadySeen = true;
                    break;
                }
            }
            if (!alreadySeen) {
                destinations[destCount++] = dest;
            }
        }

        // now find which unique destination appears the most
        String mostVisited = destinations[0];
        int maxVisits = countDestinationVisits(service, destinations[0]);

        for (int i = 1; i < destCount; i++) {
            int visits = countDestinationVisits(service, destinations[i]);
            if (visits > maxVisits) {
                maxVisits   = visits;
                mostVisited = destinations[i];
            }
        }

        return mostVisited;
    }

    /**
     * Counts how many trips went to a specific destination.
     * Simple linear scan — no data structures needed.
     */
    private static int countDestinationVisits(SmartTravelService service, String destination) {
        int count = 0;
        for (int i = 0; i < service.getTripCount(); i++) {
            if (service.getTrip(i).getDestination().equals(destination))
                count++;
        }
        return count;
    }

    /**
     * Copies styles.css from the src/dashboard folder (or working dir) into output/dashboard/.
     * If the source doesn't exist, the dashboard will still work — just without the fancy styling.
     */
    private static void copyStylesheet() {
        // look for styles.css in the common locations
        String[] possibleSources = {
            "src/dashboard/styles.css",
            "output/dashboard/styles.css",
            "styles.css"
        };

        for (String src : possibleSources) {
            File f = new File(src);
            if (f.exists() && !src.equals("output/dashboard/styles.css")) {
                try {
                    java.nio.file.Files.copy(
                        f.toPath(),
                        new File("output/dashboard/styles.css").toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                    );
                    System.out.println("[Dashboard] styles.css copied from " + src);
                    return;
                } catch (IOException e) {
                    System.out.println("[Dashboard] Could not copy styles.css: " + e.getMessage());
                }
            }
        }
        // if we couldn't find it, just warn — the HTML still works without it
        System.out.println("[Dashboard] styles.css not found — dashboard will use default browser styling.");
    }

    /**
     * Cross-platform browser launcher.
     * Supports Windows (rundll32), macOS (open), Linux (xdg-open).
     */
    private static void openInBrowser() {
        try {
            String os  = System.getProperty("os.name").toLowerCase();
            String url = new File("output/dashboard/dashboard.html").getAbsolutePath();

            ProcessBuilder pb;
            if (os.contains("win")) {
                pb = new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url);
            } else if (os.contains("mac")) {
                pb = new ProcessBuilder("open", url);
            } else {
                pb = new ProcessBuilder("xdg-open", url);
            }
            pb.start();
        } catch (IOException e) {
            System.out.println("Couldn't auto-open browser. Open output/dashboard/dashboard.html manually.");
        }
    }
}
