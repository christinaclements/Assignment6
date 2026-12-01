package eventlogger.format;

import eventlogger.LogEntry;

import java.time.format.DateTimeFormatter;

/**
 * The standard log line layout:
 * 2026-11-30 21:15:03.042 | INFO    | main         | Application started
 *
 * Columns have a fixed width so logs line up and are easy to scan, and line
 * breaks inside a message are escaped so every entry stays on one line.
 */
public class DefaultLogFormatter implements LogFormatter {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public String format(LogEntry entry) {
        String message = entry.message().replace("\r", "\\r").replace("\n", "\\n");
        return String.format("%s | %-7s | %-12s | %s",
                entry.timestamp().format(TIMESTAMP_FORMAT),
                entry.level(),
                entry.threadName(),
                message);
    }
}
