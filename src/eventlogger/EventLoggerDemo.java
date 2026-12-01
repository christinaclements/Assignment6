package eventlogger;

import com.sun.net.httpserver.HttpServer;
import eventlogger.destination.ConsoleDestination;
import eventlogger.destination.FileDestination;
import eventlogger.destination.RemoteDestination;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Console demo for the Event Logger system (Singleton pattern).
 */
public class EventLoggerDemo {

    private static final Path LOG_FILE = Path.of("logs", "app.log");
    private static final Path ARCHIVE_DIR = Path.of("logs", "archive");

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

        section("Message with a line break stays on one line");
        logger.warning("First line\nsecond line");

        section("Only WARNING and above");
        logger.setMinimumLevel(LogLevel.WARNING);
        logger.info("This info message is filtered out");
        logger.warning("This warning is still shown");
        logger.setMinimumLevel(LogLevel.DEBUG);

        section("History (" + logger.getHistory().size() + " entries)");
        for (LogEntry entry : logger.getHistory()) {
            System.out.println("  " + entry.timestamp() + "  " + entry.level() + ": " + entry.message());
        }

        section("History filtered to WARNING and above");
        for (LogEntry entry : logger.getHistory(LogLevel.WARNING)) {
            System.out.println("  " + entry.timestamp() + "  " + entry.level() + ": " + entry.message());
        }

        section("Contents of " + LOG_FILE);
        logger.flush();
        Files.readAllLines(LOG_FILE).forEach(line -> System.out.println("  " + line));

        section("Archiving");
        Path archive = logger.archive(ARCHIVE_DIR);
        System.out.println("On-demand archive written to " + archive);

        logger.startPeriodicArchiving(ARCHIVE_DIR, Duration.ofMillis(300));
        logger.info("Periodic archiving every 300 ms started");
        sleep(700);
        logger.stopPeriodicArchiving();
        try (var files = Files.list(ARCHIVE_DIR)) {
            System.out.println("Archive files now in " + ARCHIVE_DIR + ": " + files.count());
        }

        section("Changing destinations at runtime");
        List<String> received = new CopyOnWriteArrayList<>();
        HttpServer server = startFakeLogServer(received);
        URI endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/logs");

        ConsoleDestination console = new ConsoleDestination();
        logger.setDestinations(List.of(console, new RemoteDestination(endpoint)));
        printDestinations(logger);
        logger.info("Sent to the console and to the remote server");
        logger.error("Remote servers get errors too");
        System.out.println("Remote server received " + received.size() + " entries: " + received);

        logger.removeDestination(console);
        printDestinations(logger);
        logger.info("Only the remote server sees this one");
        System.out.println("Remote server received " + received.size() + " entries in total");
        server.stop(0);

        logger.setDestinations(List.of(console, file));
        logger.shutdown();
    }

    private static void printDestinations(Logger logger) {
        List<String> names = new ArrayList<>();
        logger.getDestinations().forEach(d -> names.add(d.getName()));
        System.out.println("Active destinations: " + names);
    }

    /**
     * Starts a tiny local HTTP server that stands in for a real log server,
     * so the remote destination can be demonstrated without network access.
     */
    private static HttpServer startFakeLogServer(List<String> received) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/logs", exchange -> {
            try (exchange) {
                received.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                exchange.sendResponseHeaders(204, -1);
            }
        });
        server.start();
        return server;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }
}