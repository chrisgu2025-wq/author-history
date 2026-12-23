package com.authorhistory;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("Usage: Main <authorName>");
            System.exit(2);
        }

        ArticleApiClient client = new ArticleApiClient(ArticleApiClient.DEFAULT_BASE_URL);
        try {
            List<String> history = new AuthorHistoryService(client).getAuthorHistory(args[0]);
            System.out.println("History for " + args[0] + " (" + history.size() + " items)");
            history.forEach(item -> System.out.println("- " + item));
        } catch (ApiException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
