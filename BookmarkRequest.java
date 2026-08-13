package com.trek.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class BookmarkRequest {

    @NotBlank
    private String redditPostId;

    @NotBlank
    private String postTitle;

    private String subreddit;
    private String author;
    private int upvotes;
    private int commentCount;
    private String postUrl;
    private long createdUtc;
}
