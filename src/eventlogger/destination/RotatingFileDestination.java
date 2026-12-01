package eventlogger.destination;

import eventlogger.LogEntry;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/**
 * A file destination with log rotation: when the current file would grow
 * beyond maxBytes, it is renamed to name.1, older backups
 * move up one number ( name.1 -> name.2, ...), and a fresh file is
 * started. At most maxBackups old files are kept.
 * This feature was added as a new LogDestination only; the
 * eventlogger.Logger class did not need to change.
 */
public class RotatingFileDestination implements LogDestination {

    private final Path file;
    private final long maxBytes;
    private final int maxBackups;

    private BufferedWriter writer;
    private long currentSize;

    public RotatingFileDestination(Path file, long maxBytes, int maxBackups) {
        if (maxBytes <= 0 || maxBackups < 1) {
            throw new IllegalArgumentException("maxBytes must be > 0 and maxBackups >= 1");
        }
        this.file = file;
        this.maxBytes = maxBytes;
        this.maxBackups = maxBackups;
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            openWriter();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot open log file " + file, e);
        }
    }


    public void write(LogEntry entry, String formattedLine) {
        String line = formattedLine + System.lineSeparator();
        long lineBytes = line.getBytes(StandardCharsets.UTF_8).length;
        try {
            if (currentSize > 0 && currentSize + lineBytes > maxBytes) {
                rotate();
            }
            writer.write(line);
            currentSize += lineBytes;
        } catch (IOException e) {
            System.err.println("RotatingFileDestination: could not write to " + file + ": " + e.getMessage());
        }
    }

    /** Closes the current file, shifts the backups and opens a new file. */
    private void rotate() throws IOException {
        writer.close();
        Files.deleteIfExists(backup(maxBackups));
        for (int i = maxBackups - 1; i >= 1; i--) {
            if (Files.exists(backup(i))) {
                Files.move(backup(i), backup(i + 1), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        Files.move(file, backup(1), StandardCopyOption.REPLACE_EXISTING);
        openWriter();
    }

    private void openWriter() throws IOException {
        writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        currentSize = Files.size(file);
    }

    private Path backup(int number) {
        return file.resolveSibling(file.getFileName() + "." + number);
    }


    public void flush() {
        try {
            writer.flush();
        } catch (IOException e) {
            System.err.println("RotatingFileDestination: could not flush " + file + ": " + e.getMessage());
        }
    }

    public void close() {
        try {
            writer.close();
        } catch (IOException e) {
            System.err.println("RotatingFileDestination: could not close " + file + ": " + e.getMessage());
        }
    }

    public String getName() {
        return "rotating-file(" + file + ", max " + maxBytes + " bytes, " + maxBackups + " backups)";
    }
}
