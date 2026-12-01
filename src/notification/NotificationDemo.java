package notification;

import notification.channel.SmsDecorator;

/**
 * Console demo for the Notification System (Decorator pattern).
 * Channels are simulated by printing what would be sent.
 */
public class NotificationDemo {

    public static void main(String[] args) {
        section("Basic notification");
        Notifier basic = new BasicNotifier("alex");
        basic.send("System maintenance tonight at 11 PM");

        section("SMS notification");
        Notifier sms = new SmsDecorator(new BasicNotifier("alex"), "+1 615-555-0142");
        sms.send("Your password was changed");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }
}
