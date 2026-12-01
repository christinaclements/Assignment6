package notification;

import java.util.List;

/**
 * Concrete component of the Decorator pattern: the basic in-app system
 * notification that every user receives. Channel decorators are wrapped
 * around this object to add more ways of being notified.
 */
public class BasicNotifier implements Notifier {

    private final String recipient;

    public BasicNotifier(String recipient) {
        this.recipient = recipient;
    }

    public void send(String message) {
        System.out.println("  [In-app -> " + recipient + "] " + message);
    }

    public List<String> getChannels() {
        return List.of("In-app");
    }

    public String getRecipient() {
        return recipient;
    }
}