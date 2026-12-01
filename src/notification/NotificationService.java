package notification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Sends notifications to users according to their preferences.
 * For every notification it starts with a BasicNotifier and wraps
 * one decorator around it for each channel the user chose. The result is a
 * single Notifier that delivers through all of those channels.
 */
public class NotificationService {

    private final ChannelRegistry registry;
    private final NotificationHistory history = new NotificationHistory();

    public NotificationService(ChannelRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    /** Builds the decorator chain for this user's current preferences. */
    public Notifier buildNotifierFor(User user) {
        Notifier notifier = new BasicNotifier(user.getUsername());
        for (String channel : user.getPreferences().getChannels()) {
            ChannelRegistry.ChannelDefinition definition = registry.find(channel).orElse(null);
            if (definition == null) {
                System.out.println("  (skipping unknown channel '" + channel + "')");
                continue;
            }
            String contact = user.getContact(definition.contactType()).orElse(null);
            if (contact == null) {
                System.out.println("  (skipping " + channel + ": " + user.getUsername()
                        + " has no '" + definition.contactType() + "' contact)");
                continue;
            }
            notifier = definition.factory().wrap(notifier, contact);
        }
        return notifier;
    }

    /**
     * Sends a message to the user through every channel they chose and
     * records it in the history.
     */
    public void notify(User user, String message) {
        Notifier notifier = buildNotifierFor(user);
        notifier.send(message);
        history.add(new NotificationRecord(LocalDateTime.now(), user.getUsername(),
                message, notifier.getChannels()));
    }

    /** Notifications previously sent to this user, oldest first. */
    public List<NotificationRecord> getHistoryFor(User user) {
        return history.forUser(user.getUsername());
    }

    public NotificationHistory getHistory() {
        return history;
    }

    /**
     * Turns a channel on for a user, checking first that the channel exists.
     *
     * @throws IllegalArgumentException if no such channel is registered
     */
    public void enableChannel(User user, String channelName) {
        if (registry.find(channelName).isEmpty()) {
            throw new IllegalArgumentException("Unknown channel '" + channelName
                    + "'. Available: " + registry.getChannelNames());
        }
        user.getPreferences().enable(channelName);
    }

    /** Turns a channel off for a user. */
    public void disableChannel(User user, String channelName) {
        user.getPreferences().disable(channelName);
    }

    public ChannelRegistry getRegistry() {
        return registry;
    }
}