package notification;

import java.util.Objects;

/**
 * Sends notifications to users according to their preferences.
 * For every notification it starts with a BasicNotifier and wraps
 * one decorator around it for each channel the user chose. The result is a
 * single Notifier that delivers through all of those channels.
 */
public class NotificationService {

    private final ChannelRegistry registry;

    public NotificationService(ChannelRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    /** Builds the decorator chain for this user's current preferences. */
    public Notifier buildNotifierFor(User user) {
        Notifier notifier = new BasicNotifier(user.getUsername());
        for (String channel : user.getPreferences().getChannels()) {
            ChannelRegistry.ChannelFactory factory = registry.find(channel).orElse(null);
            if (factory == null) {
                System.out.println("  (skipping unknown channel '" + channel + "')");
                continue;
            }
            notifier = factory.wrap(notifier, user);
        }
        return notifier;
    }

    /** Sends a message to the user through every channel they chose. */
    public void notify(User user, String message) {
        buildNotifierFor(user).send(message);
    }

    public ChannelRegistry getRegistry() {
        return registry;
    }
}
