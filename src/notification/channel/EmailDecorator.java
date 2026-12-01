package notification.channel;

import notification.Notifier;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete decorator that adds e-mail delivery. Unlike SMS, e-mail keeps
 * the full message and adds a subject and date, so the user has a detailed
 * record of the alert. A real system would hand this to a mail server;
 * this one prints the e-mail that would be sent.
 */
public class EmailDecorator extends NotifierDecorator {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String emailAddress;

    public EmailDecorator(Notifier wrapped, String emailAddress) {
        super(wrapped);
        this.emailAddress = emailAddress;
    }

    protected void deliver(String message) {
        System.out.println("  [Email -> " + emailAddress + "]");
        System.out.println("      Subject: Notification - " + subjectFrom(message));
        System.out.println("      Date:    " + LocalDateTime.now().format(DATE_FORMAT));
        System.out.println("      Body:    " + message);
    }

    /** Uses the first few words of the message as the subject line. */
    private static String subjectFrom(String message) {
        return message.length() <= 40 ? message : message.substring(0, 37) + "...";
    }
    public String getChannelName() {
        return "Email";
    }
}
