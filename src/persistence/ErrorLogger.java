//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package persistence;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ErrorLogger — collects all the errors that happen during a batch load,
// then writes them all out to output/logs/errors.txt in one shot at the end.
// This way the program doesn't crash on bad records; it just skips and logs them.
public class ErrorLogger {

    // where the error log ends up — matches the project structure from the spec
    private static final String LOG_PATH = "output/logs/errors.txt";

    // simple fixed-size array to hold error messages as they accumulate during a load
    private static final int MAX_ERRORS = 200;
    private static String[] errors = new String[MAX_ERRORS];
    private static int errorCount = 0;

    // source label shown in the log header (e.g. "output/data/")
    private static String sourceLabel = "";

    // ---------- public API ----------

    // call this at the START of every batch load to reset the error buffer and set source info
    public static void startBatch(String source) {
        errors = new String[MAX_ERRORS];
        errorCount = 0;
        sourceLabel = source;
    }

    // call this every time a record fails — stores the message for the final flush
    public static void log(String message) {
        if (errorCount < MAX_ERRORS) {
            errors[errorCount++] = message;
        }
    }

    // convenience overload: builds the message from an exception type + detail text
    public static void log(String exceptionType, String detail) {
        log(exceptionType + ": " + detail);
    }

    // call this at the END of a batch load to write the collected errors to disk.
    // Creates the logs directory if it doesn't exist yet.
    public static void flush() throws IOException {
        // nothing to write if no errors happened — keep the file clean
        if (errorCount == 0) return;

        // make sure output/logs/ exists
        new File("output/logs").mkdirs();

        PrintWriter out = new PrintWriter(LOG_PATH);

        // write the fancy header that matches the sample errors.txt format
        String border = "=".repeat(128);
        out.println();
        out.println(border);
        out.println("BATCH LOAD ERRORS");
        out.println("Source: " + sourceLabel);
        out.println("Time:   " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        out.println("Count:  " + errorCount);
        out.println();

        // number each error entry so it's easy to scan
        for (int i = 0; i < errorCount; i++) {
            out.printf("%2d: %s%n", (i + 1), errors[i]);
        }

        out.println(border);
        out.close();

        System.out.println("[ErrorLogger] " + errorCount + " error(s) written to " + LOG_PATH);
    }

    // tells callers how many errors were collected in the current batch
    public static int getErrorCount() {
        return errorCount;
    }

    // check if any errors occurred during the load
    public static boolean hasErrors() {
        return errorCount > 0;
    }
}
