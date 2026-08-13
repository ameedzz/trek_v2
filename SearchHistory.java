package com.trek.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "search_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String keyword;

    @Column(length = 100)
    private String subreddit;

    @Column(length = 100)
    private String author;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String searchType = "KEYWORD";

    private int resultCount;

    @CreationTimestamp
    private LocalDateTime searchedAt;
}
