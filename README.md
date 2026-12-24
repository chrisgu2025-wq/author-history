# Author History

A small Java program that calls the HackerRank mock API and returns an author's history:
their `about` text, followed by the titles of all their articles across every page.

The entry point is `AuthorHistoryService.getAuthorHistory(String author)`.

## Requirements

- JDK 17 or later
- Maven 3.9 or later
- Internet access to run the program (the tests run offline once dependencies are downloaded)

No API key or other configuration is needed.

## Run

```
mvn compile exec:java "-Dexec.args=coloneltcb"
```

Useful authors to try:

| Author | What it shows |
|---|---|
| `coloneltcb` | Two pages of articles, and one `story_title` fallback |
| `WisNorCan` | One `story_title` fallback, and one record skipped because both titles are missing |
| `saintamh` | Empty `about`, so only titles are returned |

## Test

```
mvn test
```

The tests run the real HTTP client against a local server.

## Behaviour

- `about` comes first, then titles in the order the API returns them.
- If `title` is null or empty, `story_title` is used. If both are null or empty, the record is skipped.
- An unknown author returns an empty list.
- If any request fails, an `ApiException` is thrown. A partial history is never returned.

I read "create an HTTP GET method" as a Java method that sends GET requests, not as a new REST endpoint.

## AI tools used

I used Claude Code (Claude Opus 5.6). It generated the first version of the project, including the tests
and this README. The core logic was then removed, and I wrote the service, the HTTP client methods and
two tests again myself, using the first version as a reference. I also used Claude to prepare for the
recording and to help me find mistakes while practicing. After the recording, I only removed the TODO
comments and updated this README.

## Known limitations

- Pages are fetched one at a time, so authors with many pages take longer.
- Failed requests are not retried.
- Nothing is cached, so each call reads from the API again.
- A title containing only spaces is kept, because the requirements only mention null or empty.
