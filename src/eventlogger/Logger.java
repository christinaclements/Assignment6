package eventlogger;

import eventlogger.destination.ConsoleDestination;
import eventlogger.destination.LogDestination;
import eventlogger.format.DefaultLogFormatter;
import eventlogger.format.LogFormatter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Centralized application logger, implemented with the Singleton pattern.
 * The constructor is private, so the only way to get a logger is through
 * getInstance(), which always returns the same object. Every part
 * of the application logs through one shared instance.
 */
public final class Logger {

    /**
     * Initialization-on-demand holder. The JVM loads this nested class (and
     * creates the instance) the first time getInstance() is called.
     */
    private static final class Holder {
        private static final Logger INSTANCE = new Logger();
    }

    /** Where log entries are written. Starts with the console. */
    private final List<LogDestination> destinations = new ArrayList<>();

    /** Every entry logged so far, oldest first. */
    private final List<LogEntry> history = new ArrayList<>();

    private static final DateTimeFormatter ARCHIVE_NAME_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    /** Runs periodic archiving in the background; null when not scheduled. */
    private ScheduledExecutorService archiveScheduler;

    /** Messages below this level are ignored. */
    private LogLevel minimumLevel = LogLevel.DEBUG;

    /** Turns entries into text. */
    private LogFormatter formatter = new DefaultLogFormatter();

    private Logger() {
        // Private: prevents instantiation from outside this class.
        destinations.add(new ConsoleDestination());
    }

    /** Returns the single, application-wide logger. */
    public static Logger getInstance() {
        return Holder.INSTANCE;
    }

    /** Logs a message with the given severity level. */
    public void log(LogLevel level, String message) {
        Objects.requireNonNull(level, "level");
        if (!level.isAtLeast(minimumLevel)) {
            return;
        }
        LogEntry entry = new LogEntry(LocalDateTime.now(), level,
                Thread.currentThread().getName(), message);
        history.add(entry);
        String line = format(entry);
        for (LogDestination destination : destinations) {
            destination.write(entry, line);
        }
    }

    /** Adds another place for log entries to be written. */
    public void addDestination(LogDestination destination) {
        destinations.add(Objects.requireNonNull(destination, "destination"));
    }

    /**
     * Stops writing to a destination. The destination is flushed first but
     * not closed, so the caller can still reuse it.
     *
     * @return true if the destination was in use
     */
    public boolean removeDestination(LogDestination destination) {
        destination.flush();
        return destinations.remove(destination);
    }

    /**
     * Replaces all destinations at once, e.g. after reading a config file.
     * Old destinations are flushed but not closed.
     */
    public void setDestinations(List<LogDestination> newDestinations) {
        flush();
        destinations.clear();
        for (LogDestination destination : newDestinations) {
            addDestination(destination);
        }
    }

    /** Returns the destinations currently in use. */
    public List<LogDestination> getDestinations() {
        return List.copyOf(destinations);
    }

    /** Pushes any buffered output of every destination. */
    public void flush() {
        for (LogDestination destination : destinations) {
            destination.flush();
        }
    }

    private String format(LogEntry entry) {
        return formatter.format(entry);
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warning(String message) {
        log(LogLevel.WARNING, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    /** Logs an error together with the exception that caused it. */
    public void error(String message, Throwable cause) {
        log(LogLevel.ERROR, message + " - " + cause.getClass().getSimpleName()
                + ": " + cause.getMessage());
    }

    /** Returns a copy of every logged entry, oldest first. */
    public List<LogEntry> getHistory() {
        return List.copyOf(history);
    }

    /** Returns only the entries at the given level or more severe. */
    public List<LogEntry> getHistory(LogLevel minimum) {
        List<LogEntry> result = new ArrayList<>();
        for (LogEntry entry : history) {
            if (entry.level().isAtLeast(minimum)) {
                result.add(entry);
            }
        }
        return result;
    }

    /** Removes all entries from the in-memory history. */
    public void clearHistory() {
        history.clear();
    }

    /**
     * Saves the current history to a new archive file right away and flushes
     * every destination. Useful before a risky operation or on shutdown.
     *
     * @param archiveDirectory folder for archive files (created if needed)
     * @return the archive file that was written
     */
    public Path archive(Path archiveDirectory) throws IOException {
        Files.createDirectories(archiveDirectory);
        flush();
        List<String> lines = new ArrayList<>();
        for (LogEntry entry : getHistory()) {
            lines.add(format(entry));
        }
        String baseName = "log-archive-" + LocalDateTime.now().format(ARCHIVE_NAME_FORMAT);
        Path target = archiveDirectory.resolve(baseName + ".log");
        for (int i = 1; Files.exists(target); i++) {
            target = archiveDirectory.resolve(baseName + "-" + i + ".log");
        }
        return Files.write(target, lines, StandardCharsets.UTF_8);
    }

    /**
     * Archives the history automatically every interval, on a
     * background thread. Calling this again replaces the previous schedule.
     */
    public synchronized void startPeriodicArchiving(Path archiveDirectory, Duration interval) {
        stopPeriodicArchiving();
        archiveScheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "log-archiver");
            thread.setDaemon(true);
            return thread;
        });
        long millis = interval.toMillis();
        archiveScheduler.scheduleAtFixedRate(() -> {
            try {
                archive(archiveDirectory);
            } catch (IOException e) {
                System.err.println("Logger: periodic archive failed: " + e.getMessage());
            }
        }, millis, millis, TimeUnit.MILLISECONDS);
    }

    /** Stops periodic archiving, if it is running. */
    public synchronized void stopPeriodicArchiving() {
        if (archiveScheduler != null) {
            archiveScheduler.shutdownNow();
            archiveScheduler = null;
        }
    }

    /** Stops background archiving, then flushes and closes every destination. */
    public void shutdown() {
        stopPeriodicArchiving();
        for (LogDestination destination : destinations) {
            destination.flush();
            destination.close();
        }
    }

    public LogFormatter getFormatter() {
        return formatter;
    }

    /** Changes how every log line looks, for all destinations at once. */
    public void setFormatter(LogFormatter formatter) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    public LogLevel getMinimumLevel() {
        return minimumLevel;
    }

    /** Only messages at this level or more severe will be logged. */
    public void setMinimumLevel(LogLevel minimumLevel) {
        this.minimumLevel = Objects.requireNonNull(minimumLevel, "minimumLevel");
    }
}