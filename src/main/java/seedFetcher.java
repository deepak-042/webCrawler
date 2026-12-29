
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class seedFetcher {
    private final HttpClient client;
    private final Duration timeout;

    public seedFetcher( Duration timeout) {
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.timeout = timeout;
    }

    public HttpResponse<String> fetch(URI url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(url)
                .header("user-agent", "learning crawler")
                .timeout(timeout)
                .GET()
                .build();
        return client.send(request,HttpResponse.BodyHandlers.ofString());
    }
}

