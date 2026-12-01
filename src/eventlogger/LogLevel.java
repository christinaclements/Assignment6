package eventlogger;

/**
 * Severity levels, ordered from least to most severe.
 * The declaration order is used to compare levels, so keep it sorted.
 */
public enum LogLevel {
    DEBUG,
    INFO,
    WARNING,
    ERROR;

    /** Returns true if this level is at least as severe as the other. */
    public boolean isAtLeast(LogLevel other) {
        return this.compareTo(other) >= 0;
    }
}