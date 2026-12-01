package notification.channel;

import notification.Notifier;

/**
 * Sends a push notification to a user's mobile device. This channel needs
 * a device token, a kind of contact no earlier channel used; thanks to the
 * generic contact map in notification.User, adding it did not
 * require changes to existing classes.
 */
public class PushNotificationDecorator extends NotifierDecorator {

    private final String deviceToken;

    public PushNotificationDecorator(Notifier wrapped, String deviceToken) {
        super(wrapped);
        this.deviceToken = deviceToken;
    }

    protected void deliver(String message) {
        System.out.println("  [Push -> device " + deviceToken + "] " + message);
    }

    public String getChannelName() {
        return "Push";
    }
}
