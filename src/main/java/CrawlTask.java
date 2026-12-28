import java.net.URI;

public record CrawlTask (
        URI url,
        int depth
){

}
