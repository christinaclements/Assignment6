package eventlogger;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * One logged event. Entries are immutable, so they can be shared safely
 * between threads.
 *
 * @param timestamp  when the event was logged
 * @param level      severity of the event
 * @param threadName name of the thread that logged the event
 * @param message    text of the event
 */
public record LogEntry(LocalDateTime timestamp, LogLevel level, String threadName, String message) {

    public LogEntry {
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(threadName, "threadName");
        Objects.requireNonNull(message, "message");
    }
}
