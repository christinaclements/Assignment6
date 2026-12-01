package eventlogger.destination;

import eventlogger.LogEntry;

/**
 * A place where log entries are written (console, file, remote server, ...).
 * The logger only depends on this interface, so a new destination can be
 * added by writing a new class, without changing the logger itself.
 */
public interface LogDestination {

    /**
     * Writes one entry.
     *
     * @param entry         the raw entry, for destinations that need its fields
     * @param formattedLine the entry already formatted as a single line
     */
    void write(LogEntry entry, String formattedLine);

    /** Pushes any buffered output to its final destination. */
    default void flush() {
    }

    /** Releases resources such as open files. */
    default void close() {
    }

    /** A short name for this destination, used in messages and demos. */
    String getName();
}
