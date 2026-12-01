package eventlogger.format;

import eventlogger.LogEntry;

/**
 * Turns a log entry into a single line of text. The logger uses one
 * formatter for every destination, so all output looks the same.
 */

public interface LogFormatter {

    String format(LogEntry entry);
}
