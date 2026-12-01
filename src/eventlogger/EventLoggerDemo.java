package eventlogger;

import eventlogger.destination.FileDestination;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Console demo for the Event Logger system (Singleton pattern).
 */
public class EventLoggerDemo {

    private static final Path LOG_FILE = Path.of("logs", "app.log");

    public static void main(String[] args) throws IOException {
        Logger logger = Logger.getInstance();
        System.out.println("Same instance everywhere: " + (logger == Logger.getInstance()));

        // Write to a file as well as the console.
        FileDestination file = new FileDestination(LOG_FILE);
        logger.addDestination(file);

        section("Severity levels");
        logger.debug("Loading configuration");
        logger.info("Application started");
        logger.warning("Disk usage at 85%");
        logger.error("Could not connect to database", new IllegalStateException("timeout"));

        section("Only WARNING and above");
        logger.setMinimumLevel(LogLevel.WARNING);
        logger.info("This info message is filtered out");
        logger.warning("This warning is still shown");
        logger.setMinimumLevel(LogLevel.DEBUG);

        section("History (" + logger.getHistory().size() + " entries)");
        for (LogEntry entry : logger.getHistory()) {
            System.out.println("  " + entry.level() + ": " + entry.message());
        }

        section("History filtered to WARNING and above");
        for (LogEntry entry : logger.getHistory(LogLevel.WARNING)) {
            System.out.println("  " + entry.level() + ": " + entry.message());
        }

        section("Contents of " + LOG_FILE);
        logger.flush();
        Files.readAllLines(LOG_FILE).forEach(line -> System.out.println("  " + line));
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }
}