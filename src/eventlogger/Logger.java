package eventlogger;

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

    /** Messages below this level are ignored. */
    private LogLevel minimumLevel = LogLevel.DEBUG;

    private Logger() {
        // Prevent instantiation from outside this class.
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
        System.out.println("[" + level + "] " + message);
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

    public LogLevel getMinimumLevel() {
        return minimumLevel;
    }

    /** Only messages at this level or more severe will be logged. */
    public void setMinimumLevel(LogLevel minimumLevel) {
        this.minimumLevel = Objects.requireNonNull(minimumLevel, "minimumLevel");
    }
}
