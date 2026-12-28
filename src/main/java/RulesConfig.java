import java.net.URI;
import java.time.Duration;

public record RulesConfig(
        URI seedUrl,
        int maximumDepth,
        int maximumPages,
        String allowedDomain,
        int threadCount,
        Duration timeout
) {

    public RulesConfig {
        if (seedUrl == null) {
            throw new IllegalArgumentException("seedUrl cannot be null");
        }
        String scheme = seedUrl.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http")
                || scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("scheme must be either \"http\" or \"https\"");
        }
        if (seedUrl.getHost() == null) {
            throw new IllegalArgumentException("seedUrl must have a host");
        }
        else if(allowedDomain == null || allowedDomain.isBlank()) {
            throw new IllegalArgumentException("allowedDomain cannot be blank");
        }
        else if (maximumDepth < 0) {
            throw new IllegalArgumentException("maximumDepth cannot be <= 0");
        } else if (threadCount <= 0) {
            throw new IllegalArgumentException("threadCount cannot be <= 0");
        }
        else if (maximumPages <= 0) {
            throw new IllegalArgumentException("maximumPages cannot be <= 0");
        } else if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("timeout must be positive");

        }
    }
}
