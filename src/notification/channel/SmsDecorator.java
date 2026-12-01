package notification.channel;

import notification.Notifier;

/**
 * Concrete decorator that adds SMS delivery. A real system would call an
 * SMS provider here; this one prints what would be sent. Text messages are
 * short, so long messages are cut to the 160-character SMS limit.
 */
public class SmsDecorator extends NotifierDecorator {

    private static final int SMS_LIMIT = 160;

    private final String phoneNumber;

    public SmsDecorator(Notifier wrapped, String phoneNumber) {
        super(wrapped);
        this.phoneNumber = phoneNumber;
    }

    protected void deliver(String message) {
        String text = message.length() > SMS_LIMIT
                ? message.substring(0, SMS_LIMIT - 3) + "..."
                : message;
        System.out.println("  [SMS -> " + phoneNumber + "] " + text);
    }
    public String getChannelName() {
        return "SMS";
    }
}
