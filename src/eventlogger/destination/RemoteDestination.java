package eventlogger.destination;

import eventlogger.LogEntry;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Sends each log entry to a remote log server with an HTTP POST request.
 * The request body is the formatted log line as plain text.
 */
public class RemoteDestination implements LogDestination {

    private final URI endpoint;
    private final HttpClient client;

    public RemoteDestination(URI endpoint) {
        this.endpoint = endpoint;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }


    public void write(LogEntry entry, String formattedLine) {
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofSeconds(2))
                .header("Content-Type", "text/plain; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(formattedLine, StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() >= 300) {
                System.err.println("RemoteDestination: server answered " + response.statusCode());
            }
        } catch (IOException e) {
            System.err.println("RemoteDestination: could not reach " + endpoint + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String getName() {
        return "remote(" + endpoint + ")";
    }
}
