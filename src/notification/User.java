package notification;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A user who receives notifications, with their contact details and their
 * notification preferences.
 * Contact details are stored by type ("phone", "email", "slack", "device",
 * ...) instead of one field per channel, so a new channel that needs a new
 * kind of address does not require changes to this class.
 */
public class User {

    private final String username;
    private final Map<String, String> contacts = new LinkedHashMap<>();
    private final NotificationPreferences preferences = new NotificationPreferences();

    public User(String username) {
        this.username = Objects.requireNonNull(username, "username");
    }

    /** Adds or replaces a contact detail. Returns this user for chaining. */
    public User withContact(String type, String value) {
        contacts.put(type.toLowerCase(), Objects.requireNonNull(value, "value"));
        return this;
    }

    public Optional<String> getContact(String type) {
        return Optional.ofNullable(contacts.get(type.toLowerCase()));
    }

    public String getUsername() {
        return username;
    }

    public NotificationPreferences getPreferences() {
        return preferences;
    }
}