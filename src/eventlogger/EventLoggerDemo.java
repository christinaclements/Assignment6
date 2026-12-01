package eventlogger;

/**
 * Console demo for the Event Logger system (Singleton pattern).
 */
public class EventLoggerDemo {

    public static void main(String[] args) {
        Logger first = Logger.getInstance();
        Logger second = Logger.getInstance();

        System.out.println("Both references point to the same logger: " + (first == second));
        first.log("Application started");
        second.log("This message goes through the same instance");
    }
}
