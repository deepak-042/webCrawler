# Concurrent Web Crawler

A multithreaded web crawler written in plain Java. It crawls a single domain level by level (breadth-first), fetching the pages of each level in parallel.

## Features

- Concurrent fetching with a fixed-size `ExecutorService` thread pool
- Breadth-first crawling with configurable depth and page limits
- URL normalization and duplicate detection
- Restriction to a single allowed host
- Rate limiter shared by all threads
- Configurable request timeout with validated settings
- Local test server for repeatable benchmarks

## Tech stack

- Java 17
- `java.net.http.HttpClient`
- [jsoup](https://jsoup.org/) for HTML parsing
- Maven

## How it works

1. Starts with the seed URL as depth 0.
2. Submits every URL at the current depth to the thread pool.
3. Waits for all of them to finish (`invokeAll`).
4. Normalizes the discovered links and keep the ones not seen before.
5. Uses those links as the next depth, until the depth or page limit is reached.

Only the main thread updates the visited set, so a plain `HashSet` is used here. Worker threads only download and parse pages.

## Project structure

| Class | Responsibility |
|---|---|
| `Main` | Configures and times a crawl |
| `RulesConfig` | Holds and validates crawl settings |
| `ConcurrentCrawler` | Coordinates the multithreaded crawl |
| `Crawler` | Single-threaded version, used for comparison |
| `seedFetcher` | Downloads pages |
| `LinkParser` | Extracts links from HTML |
| `UrlNormalizer` | Converts URLs to a consistent form |
| `RateLimiter` | Spaces out requests |
| `CrawlTask` | A URL and its depth (used by `Crawler`) |
| `TestServer` | Local website with simulated latency |

## Running it

1. Clone the repository and open it in IntelliJ IDEA as a Maven project.
2. Run `TestServer` and leave it running.
3. Run `Main`.

Example configuration:

```java
RulesConfig config = new RulesConfig(
        URI.create("http://localhost:8000/page/0"), // seed URL
        3,                                          // maximum depth
        500,                                        // maximum pages
        "localhost",                                // allowed host
        8,                                          // thread count
        Duration.ofSeconds(10));                    // request timeout

// Duration.ZERO disables rate limiting. Use this only for local tests.
new ConcurrentCrawler(config, Duration.ZERO).crawl();
```


## Benchmark

500 pages from the local test server, with 100 ms simulated latency per page, no rate limit and per-page logging turned off. Times are the median of 3 runs.

| Threads | Time | Pages/sec | Speedup |
|---|---|---|---|
| 1 | 54.85 s | 9.1 | 1x |
| 8 | 7.59 s | 65.9 | 7.2x |
| 32 | 2.48 s | 201.6 | 22.1x |

These results show how the crawler scales with I/O-bound work. Speeds on real websites depend on the network, the server and the rate limit.

## Limitations

- A slow page delays the start of the next depth level.
- `robots.txt` is not checked.
- Failed requests are not retried.
- Redirect targets are not added to the visited set, and redirects bypass the rate limiter.
- Only one allowed host is supported.

## Possible improvements

- `robots.txt` support and retries with backoff
- Asynchronous fetching with `CompletableFuture`
- Unit tests
- Spring Boot API to start, monitor and cancel crawls