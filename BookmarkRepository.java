package com.trek.repository;

import com.trek.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByUserIdOrderByBookmarkedAtDesc(Long userId);
    Optional<Bookmark> findByUserIdAndRedditPostId(Long userId, String redditPostId);
    boolean existsByUserIdAndRedditPostId(Long userId, String redditPostId);
    long countByUserId(Long userId);
    long count();
}
