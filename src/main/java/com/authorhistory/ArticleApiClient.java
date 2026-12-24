package com.authorhistory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Sends the HTTP GET requests and turns the JSON into records. No business rules here. */
public class ArticleApiClient {

    public static final String DEFAULT_BASE_URL = "https://jsonmock.hackerrank.com/api";

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String baseUrl;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** The base URL is a parameter so tests can point at a local server. */
    public ArticleApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Page<ArticleUser> getUsers(String username, int page) {
        // TODO 4a: GET /article_users with username and page
        String url = baseUrl + "/article_users?username=" + encode(username) + "&page=" + page;
        return get(url, new TypeReference<Page<ArticleUser>>() {
        });
    }

    public Page<Article> getArticles(String author, int page) {
        // TODO 4b: GET /articles with author and page
        String url = baseUrl + "/articles?author=" + encode(author) + "&page=" + page;
        return get(url, new TypeReference<Page<Article>>() {
        });
    }

    private <T> T get(String url, TypeReference<T> type) {
        // TODO 5: build the GET request with a timeout, send it, check for status 200, parse the JSON
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET().build();
        // turn invalid JSON, IO errors and interrupts into ApiException
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new ApiException("GET " + url + " returned HTTP " + response.statusCode());
            }
            return objectMapper.readValue(response.body(), type);
        }catch(JsonProcessingException e) {
            throw new ApiException("GET " + url + " returned invalid JSON " , e);
        }catch(IOException e) {
            throw new ApiException("GET " + url + " failed" , e);
        }catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("GET " + url + " was interrupted" , e);
        }
    }

    private static String encode(String value) {
        // TODO 4c: URL-encode the value as UTF-8
       return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
