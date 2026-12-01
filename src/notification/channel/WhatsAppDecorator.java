package notification.channel;

import notification.Notifier;

/**
 * A channel added after the system was built. Supporting WhatsApp only
 * required this new class and one register call; no existing
 * notifier, decorator or service code was changed.
 */
public class WhatsAppDecorator extends NotifierDecorator {

    private final String phoneNumber;

    public WhatsAppDecorator(Notifier wrapped, String phoneNumber) {
        super(wrapped);
        this.phoneNumber = phoneNumber;
    }

    protected void deliver(String message) {
        System.out.println("  [WhatsApp -> " + phoneNumber + "] " + message);
    }

    public String getChannelName() {
        return "WhatsApp";
    }
}
