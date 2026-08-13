package com.trek.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RedditPostResponse {

    private String redditId;
    private String title;
    private String subreddit;
    private String author;
    private int upvotes;
    private int commentCount;
    private String url;
    private String permalink;
    private String selftext;
    private long createdUtc;
    private double rankScore;
    private boolean bookmarked;
}
