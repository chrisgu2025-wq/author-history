package com.authorhistory;

import java.util.ArrayList;
import java.util.List;

/** Holds the rules for building an author's history. */
public class AuthorHistoryService {

    private final ArticleApiClient client;

    public AuthorHistoryService(ArticleApiClient client) {
        this.client = client;
    }

    /**
     * Returns the author's "about" text (if any), followed by their article titles in API order.
     * An unknown author gives an empty list.
     *
     * @throws ApiException if any request fails; a partial history is never returned
     */
    public List<String> getAuthorHistory(String author) {
        if(author == null || author.isBlank()) {
            throw new IllegalArgumentException("author must not be blank");
        }

        List<String> history = new ArrayList<>();
        addAbout(author, history);
        addArticleTitles(author, history);
        return history;
    }

    private void addAbout(String author, List<String> history) {
        for (ArticleUser user : client.getUsers(author, 1).data()) {
            if (hasText(user.about())) {
                history.add(user.about());
            }
        }
    }

    private void addArticleTitles(String author, List<String> history) {
        int page = 1;
        int totalPages;
        do {
            Page<Article> response = client.getArticles(author, page);
            totalPages = response.totalPages();
            for (Article article: response.data()) {
                String title = resolveTitle(article);
                if (title != null) {
                    history.add(title);
                }
            }
            page++;
        } while(page <= totalPages);
    }

    private static String resolveTitle(Article article) {
        if (hasText(article.title())) {
            return article.title();
        }
        if (hasText(article.storyTitle())) {
            return article.storyTitle();
        }
       return null;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }
}
