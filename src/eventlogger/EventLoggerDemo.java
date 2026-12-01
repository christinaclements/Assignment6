package eventlogger;

/**
 * Console demo for the Event Logger system (Singleton pattern).
 */
public class EventLoggerDemo {

    public static void main(String[] args) {
        Logger logger = Logger.getInstance();
        System.out.println("Same instance everywhere: " + (logger == Logger.getInstance()));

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
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }
}