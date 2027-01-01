import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class LinkParser {
    public List<URI> parse(String html, URI baseurl){
        List<URI> links = new ArrayList<>();

        for (Element anchor : Jsoup.parse(html,baseurl.toString()).getElementsByTag("a")){
            String link = anchor.absUrl("href");
            int hash = link.indexOf('#');
            if(hash >= 0){
                link = link.substring(0, hash);
            }
            if (!link.startsWith("http://") && !link.startsWith("https://")){
                continue;
            }
            try {
                links.add(URI.create(link));
            }catch (IllegalArgumentException e){
                System.out.println(e.getMessage());
            }
        }
        return links;
    }
}
