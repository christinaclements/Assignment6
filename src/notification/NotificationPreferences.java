package notification;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The channels a user has chosen to receive notifications on, besides the
 * basic in-app notification that everyone gets. Channel names are stored
 * in lower case, in the order they were chosen.
 */
public class NotificationPreferences {

    private final Set<String> channels = new LinkedHashSet<>();

    /** Replaces the user's choice with exactly these channels. */
    public void choose(String... channelNames) {
        channels.clear();
        Arrays.stream(channelNames).map(String::toLowerCase).forEach(channels::add);
    }

    /** Turns one channel on. Has no effect if it is already on. */
    public void enable(String channelName) {
        channels.add(channelName.toLowerCase());
    }

    /** Turns one channel off. Has no effect if it is already off. */
    public void disable(String channelName) {
        channels.remove(channelName.toLowerCase());
    }

    public boolean isEnabled(String channelName) {
        return channels.contains(channelName.toLowerCase());
    }

    /** The chosen channels, in the order they were chosen. */
    public List<String> getChannels() {
        return List.copyOf(channels);
    }
}