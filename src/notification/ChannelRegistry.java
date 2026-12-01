package notification;

import notification.channel.EmailDecorator;
import notification.channel.SlackDecorator;
import notification.channel.SmsDecorator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Knows which notification channels exist and how to create the decorator
 * for each one. The service uses it to turn a user's preferences into a
 * chain of decorators.
 */
public class ChannelRegistry {

    /**
     * Creates the decorator for one channel.
     *  inner is the notifier to wrap; user supplies the
     * contact details the channel needs.
     */

    public interface ChannelFactory {
        Notifier wrap(Notifier inner, User user);
    }

    private final Map<String, ChannelFactory> factories = new LinkedHashMap<>();

    /** Creates a registry that already knows SMS, Email and Slack. */
    public static ChannelRegistry withDefaults() {
        ChannelRegistry registry = new ChannelRegistry();
        registry.register("sms", (inner, user) -> new SmsDecorator(inner, user.getPhoneNumber()));
        registry.register("email", (inner, user) -> new EmailDecorator(inner, user.getEmail()));
        registry.register("slack", (inner, user) -> new SlackDecorator(inner, user.getSlackHandle()));
        return registry;
    }

    /** Adds a channel, or replaces an existing channel with the same name. */
    public void register(String channelName, ChannelFactory factory) {
        factories.put(channelName.toLowerCase(), Objects.requireNonNull(factory, "factory"));
    }

    public Optional<ChannelFactory> find(String channelName) {
        return Optional.ofNullable(factories.get(channelName.toLowerCase()));
    }

    /** Names of all available channels. */
    public List<String> getChannelNames() {
        return List.copyOf(factories.keySet());
    }
}
