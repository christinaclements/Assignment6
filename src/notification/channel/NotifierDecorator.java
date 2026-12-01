package notification.channel;

import notification.Notifier;

import java.util.Objects;

/**
 * Base decorator of the Decorator design pattern.
 * A decorator is a Notifier and also has a Notifier
 * (the one it wraps). When asked to send, it first lets the wrapped
 * notifier send, then adds its own channel on top. Because of that,
 * decorators can be stacked in any number and order at runtime.
 * Subclasses only implement deliver(String), the part that is
 * specific to their channel.
 */
public abstract class NotifierDecorator implements Notifier {

    private final Notifier wrapped;

    protected NotifierDecorator(Notifier wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
    }

    public final void send(String message) {
        wrapped.send(message);
        deliver(message);
    }

    /** Sends the message through this decorator's own channel. */
    protected abstract void deliver(String message);
}
