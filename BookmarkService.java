package com.trek.service.impl;

import com.trek.dto.request.BookmarkRequest;
import com.trek.entity.Bookmark;
import com.trek.entity.User;
import com.trek.exception.UserNotFoundException;
import com.trek.repository.BookmarkRepository;
import com.trek.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private static final Logger log = LoggerFactory.getLogger(BookmarkService.class);

    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;

    @Transactional
    public Bookmark addBookmark(Long userId, BookmarkRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        if (bookmarkRepository.existsByUserIdAndRedditPostId(userId, request.getRedditPostId())) {
            throw new IllegalStateException("Post already bookmarked");
        }

        Bookmark bookmark = Bookmark.builder()
            .user(user)
            .redditPostId(request.getRedditPostId())
            .postTitle(request.getPostTitle())
            .subreddit(request.getSubreddit())
            .author(request.getAuthor())
            .upvotes(request.getUpvotes())
            .commentCount(request.getCommentCount())
            .postUrl(request.getPostUrl())
            .createdUtc(request.getCreatedUtc())
            .build();

        Bookmark saved = bookmarkRepository.save(bookmark);
        log.info("[Bookmarks] User {} bookmarked post '{}'", userId, request.getRedditPostId());
        return saved;
    }

    @Transactional
    public void removeBookmark(Long userId, String redditPostId) {
        Bookmark bookmark = bookmarkRepository
            .findByUserIdAndRedditPostId(userId, redditPostId)
            .orElseThrow(() -> new IllegalArgumentException("Bookmark not found"));

        bookmarkRepository.delete(bookmark);
        log.info("[Bookmarks] User {} removed bookmark '{}'", userId, redditPostId);
    }

    public List<Bookmark> getUserBookmarks(Long userId) {
        return bookmarkRepository.findByUserIdOrderByBookmarkedAtDesc(userId);
    }

    public boolean isBookmarked(Long userId, String redditPostId) {
        return bookmarkRepository.existsByUserIdAndRedditPostId(userId, redditPostId);
    }
}
