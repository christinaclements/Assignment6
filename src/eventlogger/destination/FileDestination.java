package eventlogger.destination;

import eventlogger.LogEntry;
import eventlogger.LogLevel;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Appends log entries to a text file so they are kept for later analysis
 * and audits. Output is buffered for speed; ERROR entries are flushed to
 * disk right away so they are not lost if the application crashes.
 */
public class FileDestination implements LogDestination {

    private final Path file;
    private final BufferedWriter writer;

    /** Opens (or creates) the file in append mode. */
    public FileDestination(Path file) {
        this.file = file;
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            this.writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot open log file " + file, e);
        }
    }

    public void write(LogEntry entry, String formattedLine) {
        try {
            writer.write(formattedLine);
            writer.newLine();
            if (entry.level() == LogLevel.ERROR) {
                writer.flush();
            }
        } catch (IOException e) {
            System.err.println("FileDestination: could not write to " + file + ": " + e.getMessage());
        }
    }

    public void flush() {
        try {
            writer.flush();
        } catch (IOException e) {
            System.err.println("FileDestination: could not flush " + file + ": " + e.getMessage());
        }
    }

    public void close() {
        try {
            writer.close();
        } catch (IOException e) {
            System.err.println("FileDestination: could not close " + file + ": " + e.getMessage());
        }
    }

    public Path getFile() {
        return file;
    }

    public String getName() {
        return "file(" + file + ")";
    }
}
