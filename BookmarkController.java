package com.trek.controller;

import com.trek.dto.request.BookmarkRequest;
import com.trek.dto.response.ApiResponse;
import com.trek.entity.Bookmark;
import com.trek.security.UserDetailsImpl;
import com.trek.service.impl.BookmarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
@Tag(name = "Bookmarks", description = "Save and manage bookmarked Reddit posts")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @GetMapping
    @Operation(summary = "Get all bookmarks for the current user")
    public ResponseEntity<ApiResponse<List<Bookmark>>> getBookmarks(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<Bookmark> bookmarks = bookmarkService.getUserBookmarks(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(bookmarks));
    }

    @PostMapping
    @Operation(summary = "Bookmark a Reddit post")
    public ResponseEntity<ApiResponse<Bookmark>> addBookmark(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody BookmarkRequest request) {
        Bookmark bookmark = bookmarkService.addBookmark(userDetails.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Post bookmarked", bookmark));
    }

    @DeleteMapping("/{redditPostId}")
    @Operation(summary = "Remove a bookmark")
    public ResponseEntity<ApiResponse<Void>> removeBookmark(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String redditPostId) {
        bookmarkService.removeBookmark(userDetails.getId(), redditPostId);
        return ResponseEntity.ok(ApiResponse.success("Bookmark removed", null));
    }

    @GetMapping("/{redditPostId}/check")
    @Operation(summary = "Check if a post is bookmarked")
    public ResponseEntity<ApiResponse<Boolean>> checkBookmark(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String redditPostId) {
        boolean bookmarked = bookmarkService.isBookmarked(userDetails.getId(), redditPostId);
        return ResponseEntity.ok(ApiResponse.success(bookmarked));
    }
}
