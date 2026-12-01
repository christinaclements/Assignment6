package eventlogger.destination;

import eventlogger.LogEntry;
import eventlogger.LogLevel;

/**
 * Writes log entries to the console so activity can be watched in real time.
 * Errors go to standard error and everything else to standard output.
 */
public class ConsoleDestination implements LogDestination {

    public void write(LogEntry entry, String formattedLine) {
        if (entry.level() == LogLevel.ERROR) {
            System.err.println(formattedLine);
        } else {
            System.out.println(formattedLine);
        }
    }

    public void flush() {
        System.out.flush();
        System.err.flush();
    }

    public String getName() {
        return "console";
    }
}
