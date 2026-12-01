package notification.channel;

import notification.Notifier;

/**
 * Concrete decorator that posts the notification to a Slack channel or
 * user. This prints the post that would be made.
 */
public class SlackDecorator extends NotifierDecorator {

    private final String slackTarget;

    /**
     * @param slackTarget a channel such as #dev-team or a user
     *                    such as @alex
     */
    public SlackDecorator(Notifier wrapped, String slackTarget) {
        super(wrapped);
        this.slackTarget = slackTarget;
    }

    protected void deliver(String message) {
        System.out.println("  [Slack -> " + slackTarget + "] :bell: " + message);
    }
    public String getChannelName() {
        return "Slack";
    }
}
