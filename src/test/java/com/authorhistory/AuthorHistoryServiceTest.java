package com.authorhistory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs the real client and service against a local HTTP server, so no internet is needed. */
class AuthorHistoryServiceTest {

    private static final String EMPTY = "{\"page\":1,\"total_pages\":0,\"data\":[]}";

    private final Map<String, String> responses = new HashMap<>();
    private final List<String> requests = new ArrayList<>();
    private int status = 200;
    private HttpServer server;
    private AuthorHistoryService service;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            String request = exchange.getRequestURI().toString();
            requests.add(request);
            byte[] body = responses.getOrDefault(request, EMPTY).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        String baseUrl = "http://" + server.getAddress().getAddress().getHostAddress()
                + ":" + server.getAddress().getPort();
        service = new AuthorHistoryService(new ArticleApiClient(baseUrl));
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void putsAboutFirstAndReadsEveryPage() {
        // TODO 6a: a user with an about text and 3 pages of articles
        // check the order of the result and that 4 requests were sent
        user("bob", "\"Java dev\"");
        articles("bob", 1, 3, "{\"title\":\"A\"}");
        articles("bob", 2, 3, "{\"title\":\"B\"}");
        articles("bob", 3, 3, "{\"title\":\"C\"}");

        assertEquals(List.of("Java dev", "A", "B", "C"), service.getAuthorHistory("bob"));
        assertEquals(4, requests.size());
    }

    @Test
    void fallsBackToStoryTitleAndSkipsWhenBothAreMissing() {
        // TODO 6b: one page with every title / story_title combination
        // check the fallback and that empty records are skipped
        articles("bob", 1, 1,
                "{\"title\":\"Title\",\"story_title\":\"ignored\"},"
                        + "{\"title\":null,\"story_title\":\"Story 1\"},"
                        + "{\"title\":\"\",\"story_title\":\"Story 2\"},"
                        + "{\"title\":null,\"story_title\":null},"
                        + "{\"title\":\"\",\"story_title\":\"\"}");

        assertEquals(List.of("Title", "Story 1", "Story 2"), service.getAuthorHistory("bob"));
    }

    @Test
    void skipsNullOrEmptyAbout() {
        user("null-about", "null");
        user("empty-about", "\"\"");

        assertEquals(List.of(), service.getAuthorHistory("null-about"));
        assertEquals(List.of(), service.getAuthorHistory("empty-about"));
    }

    @Test
    void returnsEmptyListForUnknownAuthor() {
        assertEquals(List.of(), service.getAuthorHistory("nobody"));
    }

    @Test
    void encodesTheAuthorName() {
        service.getAuthorHistory("a&b");

        assertEquals(
                List.of("/article_users?username=a%26b&page=1", "/articles?author=a%26b&page=1"),
                requests);
    }

    @Test
    void failsOnHttpError() {
        status = 500;

        assertThrows(ApiException.class, () -> service.getAuthorHistory("bob"));
    }

    @Test
    void failsOnInvalidJson() {
        responses.put("/article_users?username=bob&page=1", "not json");

        assertThrows(ApiException.class, () -> service.getAuthorHistory("bob"));
    }

    @Test
    void rejectsBlankAuthor() {
        assertThrows(IllegalArgumentException.class, () -> service.getAuthorHistory(" "));
    }

    private void user(String name, String aboutJson) {
        responses.put("/article_users?username=" + name + "&page=1",
                "{\"page\":1,\"total_pages\":1,\"data\":[{\"username\":\"" + name
                        + "\",\"about\":" + aboutJson + "}]}");
    }

    private void articles(String author, int page, int totalPages, String recordsJson) {
        responses.put("/articles?author=" + author + "&page=" + page,
                "{\"page\":" + page + ",\"total_pages\":" + totalPages
                        + ",\"data\":[" + recordsJson + "]}");
    }
}
