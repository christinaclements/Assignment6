package notification;

import notification.channel.EmailDecorator;
import notification.channel.SlackDecorator;
import notification.channel.SmsDecorator;
import notification.channel.WhatsAppDecorator;

import java.util.List;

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
        User alex = new User("alex", "+1 615-555-0142", "alex@example.com", "@alex");
        User sam = new User("sam", "+1 615-555-0199", "sam@example.com", "@sam");
        alex.getPreferences().choose("sms", "email");
        sam.getPreferences().choose("slack");

        for (User user : List.of(alex, sam)) {
            System.out.println(user.getUsername() + " prefers " + user.getPreferences().getChannels());
            service.notify(user, "New version 2.0 is available");
        }

        section("Adding a new channel (WhatsApp) at runtime");
        service.getRegistry().register("whatsapp",
                (inner, user) -> new WhatsAppDecorator(inner, user.getPhoneNumber()));
        System.out.println("Available channels: " + service.getRegistry().getChannelNames());
        sam.getPreferences().choose("slack", "whatsapp");
        service.notify(sam, "Your order has shipped");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }
}