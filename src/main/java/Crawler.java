import java.io.IOException;
import java.net.URI;
import java.net.http.HttpResponse;
import java.util.*;

public class Crawler {
    public final RulesConfig rulesConfig;
    public final seedFetcher fetcher;
    public final LinkParser linkParser = new LinkParser();
    private final UrlNormalizer normalizer = new UrlNormalizer();

    public Crawler(RulesConfig rulesConfig) {
        this.rulesConfig = rulesConfig;
        this.fetcher = new seedFetcher(rulesConfig.timeout());
    }
    public void crawl(){
        Queue<CrawlTask>  queue = new ArrayDeque<>();
        Set<URI> visited = new HashSet<>();
        int attempted = 0;
        URI seed = normalizer.normalize(rulesConfig.seedUrl());
        queue.add(new CrawlTask(seed, 0));
        visited.add(seed);
        while(!queue.isEmpty() && attempted < rulesConfig.maximumPages()){
            CrawlTask task = queue.poll();
            attempted++;

            try{
                Thread.sleep(200);
                HttpResponse<String> response = fetcher.fetch(task.url());
                System.out.println(response.statusCode() + " depth=" + task.depth() + " " + task.url());

                String type = response.headers().firstValue("Content-Type").orElse("");
                if (response.statusCode() != 200
                        || !type.toLowerCase().startsWith("text/html")
                        || !isAllowed(response.uri())      // redirected off-site
                        || task.depth() >= rulesConfig.maximumDepth()) {
                    continue;
                }
                for (URI raw : linkParser.parse(response.body(), response.uri())) {
                    URI link = normalizer.normalize(raw);
                    if (isAllowed(link) && visited.add(link)) {
                        queue.add(new CrawlTask(link, task.depth() + 1));
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (IOException e) {
                System.err.println("Failed: " + task.url() + " (" + e.getMessage() + ")");
            }
        }
        System.out.println("Attempted " + attempted + " pages");
    }
    private boolean isAllowed(URI url) {
        return rulesConfig.allowedDomain().equalsIgnoreCase(url.getHost());
    }
}
