package notification;

import java.time.LocalDateTime;
import java.util.List;

/**
 * One sent notification: who received it, what it said, when it was sent
 * and which channels delivered it.
 */
public record NotificationRecord(LocalDateTime sentAt, String recipient, String message,
                                 List<String> channels) {

    public NotificationRecord {
        channels = List.copyOf(channels);
    }
}
