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
        // TODO 1a: reject a null or blank author
        // create the history list, add the about text, add the article titles, return it
        if(author == null || author.isBlank()) {
            throw new IllegalArgumentException("author must not be blank");
        }

        List<String> history = new ArrayList<>();
        addAbout(author, history);
        addArticleTitles(author, history);
        return history;
    }

    private void addAbout(String author, List<String> history) {
        // TODO 1b: get the user (page 1) and add the about text if it is not empty
        for (ArticleUser user : client.getUsers(author, 1).data()) {
            if (hasText(user.about())) {
                history.add(user.about());
            }
        }
    }

    private void addArticleTitles(String author, List<String> history) {
        // TODO 2: read every page of articles (do-while until total_pages)
        // add the resolved title of each article, skip it when there is none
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
        // TODO 3: use title, then story_title, otherwise return null
        if (hasText(article.title())) {
            return article.title();
        }
        if (hasText(article.storyTitle())) {
            return article.storyTitle();
        }
       return null;
    }

    private static boolean hasText(String value) {
        // TODO 1c: true when the value is not null and not empty
        return value != null && !value.isEmpty();
    }
}
