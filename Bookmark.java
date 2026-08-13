package com.trek.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookmarks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "reddit_post_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "reddit_post_id", nullable = false, length = 50)
    private String redditPostId;

    @Column(nullable = false, length = 500)
    private String postTitle;

    @Column(length = 100)
    private String subreddit;

    @Column(length = 100)
    private String author;

    private int upvotes;

    private int commentCount;

    @Column(length = 1000)
    private String postUrl;

    private long createdUtc;

    @CreationTimestamp
    private LocalDateTime bookmarkedAt;
}
