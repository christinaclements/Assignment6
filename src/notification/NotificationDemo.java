package notification;

import notification.channel.EmailDecorator;
import notification.channel.PushNotificationDecorator;
import notification.channel.SlackDecorator;
import notification.channel.SmsDecorator;
import notification.channel.WhatsAppDecorator;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Console demo for the Notification System (Decorator pattern).
 * Channels are simulated by printing what would be sent.
 */
public class NotificationDemo {

    private static final DateTimeFormatter time_format = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        section("Basic notification");
        Notifier basic = new BasicNotifier("alex");
        basic.send("System maintenance tonight at 11 PM");

        section("SMS notification");
        Notifier sms = new SmsDecorator(new BasicNotifier("alex"), "+1 615-555-0142");
        sms.send("Your password was changed");

        section("Email notification");
        Notifier email = new EmailDecorator(new BasicNotifier("alex"), "alex@example.com");
        email.send("Your monthly account statement is ready to view");

        section("Slack notification");
        Notifier slack = new SlackDecorator(new BasicNotifier("alex"), "#dev-team");
        slack.send("Build 42 deployed to staging");

        section("SMS + Email at the same time");
        Notifier smsAndEmail = new EmailDecorator(
                new SmsDecorator(new BasicNotifier("alex"), "+1 615-555-0142"),
                "alex@example.com");
        System.out.println("Channels: " + smsAndEmail.getChannels());
        smsAndEmail.send("Suspicious login blocked");

        section("Every channel at once");
        Notifier everything = new SlackDecorator(
                new EmailDecorator(
                        new SmsDecorator(new BasicNotifier("alex"), "+1 615-555-0142"),
                        "alex@example.com"),
                "@alex");
        System.out.println("Channels: " + everything.getChannels());
        everything.send("Server is down");

        section("Users choose their own channels");
        NotificationService service = new NotificationService(ChannelRegistry.withDefaults());
        User alex = new User("alex")
                .withContact("phone", "+1 615-555-0142")
                .withContact("email", "alex@example.com")
                .withContact("slack", "@alex");
        User sam = new User("sam")
                .withContact("phone", "+1 615-555-0199")
                .withContact("email", "sam@example.com")
                .withContact("slack", "@sam");
        alex.getPreferences().choose("sms", "email");
        sam.getPreferences().choose("slack");

        for (User user : List.of(alex, sam)) {
            System.out.println(user.getUsername() + " prefers " + user.getPreferences().getChannels());
            service.notify(user, "New version 2.0 is available");
        }

        section("Adding a new channel (WhatsApp) at runtime");
        service.getRegistry().register("whatsapp", "phone", WhatsAppDecorator::new);
        System.out.println("Available channels: " + service.getRegistry().getChannelNames());
        sam.getPreferences().choose("slack", "whatsapp");
        service.notify(sam, "Your order has shipped");

        section("Reusing the same channels for a new kind of contact (Push)");
        service.getRegistry().register("push", "device", PushNotificationDecorator::new);
        alex.withContact("device", "a1b2-c3d4");
        alex.getPreferences().choose("push", "email");
        sam.getPreferences().choose("push", "slack");
        service.notify(alex, "Payment received");
        service.notify(sam, "Payment received"); // sam has no device, push is skipped

        section("Enabling and disabling channels");
        service.disableChannel(alex, "email");
        service.enableChannel(alex, "sms");
        System.out.println("alex now has " + alex.getPreferences().getChannels()
                + " (email enabled? " + alex.getPreferences().isEnabled("email") + ")");
        service.notify(alex, "Weekly summary is ready");
        try {
            service.enableChannel(alex, "carrier-pigeon");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        section("Notification history");
        for (User user : List.of(alex, sam)) {
            System.out.println(user.getUsername() + ":");
            for (NotificationRecord record : service.getHistoryFor(user)) {
                System.out.printf("  %s  %-28s via %s%n",
                        record.sentAt().format(time_format), record.message(), record.channels());
            }
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }
}