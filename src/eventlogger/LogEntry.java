package eventlogger;

import java.util.Objects;

/**
 * One logged event. Entries are immutable, so they can be shared safely.
 *
 * @param level   severity of the event
 * @param message text of the event
 */
public record LogEntry(LogLevel level, String message) {

    public LogEntry {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(message, "message");
    }
}
