package notification;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps a record of every notification sent, so users can confirm which
 * channels were used for each alert.
 */
public class NotificationHistory {

    private final List<NotificationRecord> records = new ArrayList<>();

    public void add(NotificationRecord record) {
        records.add(record);
    }

    /** Every record, oldest first. */
    public List<NotificationRecord> getAll() {
        return List.copyOf(records);
    }

    /** Only the records sent to the given user, oldest first. */
    public List<NotificationRecord> forUser(String username) {
        List<NotificationRecord> result = new ArrayList<>();
        for (NotificationRecord record : records) {
            if (record.recipient().equals(username)) {
                result.add(record);
            }
        }
        return result;
    }
}
