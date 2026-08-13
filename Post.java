package com.trek.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Post {

    @Id
    @Column(length = 50)
    private String redditId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 100)
    private String subreddit;

    @Column(length = 100)
    private String author;

    private int upvotes;

    private int commentCount;

    @Column(length = 1000)
    private String url;

    @Column(length = 1000)
    private String permalink;

    @Column(columnDefinition = "TEXT")
    private String selftext;

    private long createdUtc;

    private double score;

    @CreationTimestamp
    private LocalDateTime cachedAt;
}
