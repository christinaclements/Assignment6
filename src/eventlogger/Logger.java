package eventlogger;

import eventlogger.destination.ConsoleDestination;
import eventlogger.destination.LogDestination;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    /** Messages below this level are ignored. */
    private LogLevel minimumLevel = LogLevel.DEBUG;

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
        LogEntry entry = new LogEntry(level, message);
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

    /** Pushes any buffered output of every destination. */
    public void flush() {
        for (LogDestination destination : destinations) {
            destination.flush();
        }
    }

    private String format(LogEntry entry) {
        return "[" + entry.level() + "] " + entry.message();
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

    public LogLevel getMinimumLevel() {
        return minimumLevel;
    }

    /** Only messages at this level or more severe will be logged. */
    public void setMinimumLevel(LogLevel minimumLevel) {
        this.minimumLevel = Objects.requireNonNull(minimumLevel, "minimumLevel");
    }
}