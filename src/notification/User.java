package notification;

import java.util.Objects;

/**
 * A user who receives notifications, with their contact details and their
 * notification preferences.
 */
public class User {

    private final String username;
    private final String phoneNumber;
    private final String email;
    private final String slackHandle;
    private final NotificationPreferences preferences = new NotificationPreferences();

    public User(String username, String phoneNumber, String email, String slackHandle) {
        this.username = Objects.requireNonNull(username, "username");
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.slackHandle = slackHandle;
    }

    public String getUsername() {
        return username;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getSlackHandle() {
        return slackHandle;
    }

    public NotificationPreferences getPreferences() {
        return preferences;
    }
}
