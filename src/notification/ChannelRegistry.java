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
 * Every channel is described by the type of contact it needs (for example
 * "phone") and a factory that wraps a notifier given that contact. Because
 * every decorator has a  (Notifier, String) constructor, a channel is
 * usually registered with a constructor reference:
 * registry.register("sms", "phone", SmsDecorator::new);
 *
 */
public class ChannelRegistry {

    /** Creates the decorator for one channel around inner. */
    public interface ChannelFactory {
        Notifier wrap(Notifier inner, String contact);
    }

    /** What the registry stores for each channel. */
    public record ChannelDefinition(String name, String contactType, ChannelFactory factory) {
    }

    private final Map<String, ChannelDefinition> channels = new LinkedHashMap<>();

    /** Creates a registry that already knows SMS, Email and Slack. */
    public static ChannelRegistry withDefaults() {
        ChannelRegistry registry = new ChannelRegistry();
        registry.register("sms", "phone", SmsDecorator::new);
        registry.register("email", "email", EmailDecorator::new);
        registry.register("slack", "slack", SlackDecorator::new);
        return registry;
    }

    /**
     * Adds a channel, or replaces an existing channel with the same name.
     *
     * @param channelName name users choose in their preferences
     * @param contactType which of the user's contacts the channel needs
     * @param factory     creates the decorator for this channel
     */
    public void register(String channelName, String contactType, ChannelFactory factory) {
        String name = channelName.toLowerCase();
        channels.put(name, new ChannelDefinition(name, contactType.toLowerCase(),
                Objects.requireNonNull(factory, "factory")));
    }

    public Optional<ChannelDefinition> find(String channelName) {
        return Optional.ofNullable(channels.get(channelName.toLowerCase()));
    }

    /** Names of all available channels. */
    public List<String> getChannelNames() {
        return List.copyOf(channels.keySet());
    }
}