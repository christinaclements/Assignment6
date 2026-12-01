package notification;

import java.util.List;

/**
 * Component interface of the Decorator design pattern.
 * Both the basic notifier and every channel decorator (SMS, Email, Slack,
 * ...) implement this interface, so they can be wrapped inside each other
 * in any combination and still be used as a single Notifier.
 */
public interface Notifier {

    /** Sends the message through this notifier. */
    void send(String message);

    /**
     * Names of every channel this notifier delivers to, innermost first.
     * For a stack of decorators this lists the whole chain,
     * e.g.  [In-app, SMS, Email].
     */
    List<String> getChannels();
}
