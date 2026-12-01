package eventlogger;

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

    private Logger() {
        // Prevent instantiation from outside this class.
    }

    /** Returns the single, application-wide logger. */
    public static Logger getInstance() {
        return Holder.INSTANCE;
    }

    /** Logs a message to the console. */
    public void log(String message) {
        System.out.println(message);
    }
}
