import java.net.URI;
import java.time.Duration;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        RulesConfig config = new RulesConfig(
                URI.create("http://localhost:8000/page/0"),
                3, 500, "localhost", 32, Duration.ofSeconds(10));
        long start = System.nanoTime();
        //Crawler crawler = new Crawler(config);
        ConcurrentCrawler crawler = new ConcurrentCrawler(config , Duration.ZERO);
        crawler.crawl();
        double seconds = (System.nanoTime() - start) / 1e9;
        System.out.printf("Time: %.2f s%n", seconds);

    }
}
