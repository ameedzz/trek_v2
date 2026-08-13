package com.trek.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "trending_keywords")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrendingKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 200)
    private String keyword;

    @Builder.Default
    private long searchCount = 1L;

    @UpdateTimestamp
    private LocalDateTime lastSearched;
}
