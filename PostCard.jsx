import React from 'react';
import { ArrowUp, MessageSquare, Bookmark, BookmarkCheck, ExternalLink, Clock } from 'lucide-react';

export default function PostCard({ post, onBookmark, onRemoveBookmark }) {
  const ago = (utc) => {
    const diff = Math.floor(Date.now() / 1000 - utc);
    if (diff < 3600)  return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
  };

  const score = post.rankScore ? post.rankScore.toFixed(1) : null;

  return (
    <div className="bg-dark-800 border border-dark-600 rounded-xl p-4 hover:border-dark-500
                    transition-colors animate-fade-in group">
      <div className="flex items-start justify-between gap-3">
        <div className="flex-1 min-w-0">
          {/* Subreddit + author */}
          <div className="flex items-center gap-2 text-xs text-gray-500 mb-1.5">
            <span className="text-brand-400 font-medium">r/{post.subreddit}</span>
            <span>·</span>
            <span>u/{post.author}</span>
            <span>·</span>
            <Clock className="w-3 h-3" />
            <span>{ago(post.createdUtc)}</span>
          </div>

          {/* Title */}
          <h3 className="text-sm font-medium text-gray-100 leading-snug mb-3 line-clamp-2">
            {post.title}
          </h3>

          {/* Stats row */}
          <div className="flex items-center gap-4 text-xs text-gray-500">
            <span className="flex items-center gap-1">
              <ArrowUp className="w-3.5 h-3.5 text-brand-400" />
              {post.upvotes?.toLocaleString()}
            </span>
            <span className="flex items-center gap-1">
              <MessageSquare className="w-3.5 h-3.5" />
              {post.commentCount?.toLocaleString()}
            </span>
            {score && (
              <span className="text-xs bg-brand-500/10 text-brand-400 px-1.5 py-0.5 rounded font-mono">
                ★ {score}
              </span>
            )}
          </div>
        </div>

        {/* Actions */}
        <div className="flex flex-col items-center gap-2 flex-shrink-0">
          <a
            href={post.permalink || post.url}
            target="_blank"
            rel="noopener noreferrer"
            className="p-2 text-gray-500 hover:text-gray-300 hover:bg-dark-600 rounded-lg transition-colors"
            title="Open on Reddit"
          >
            <ExternalLink className="w-4 h-4" />
          </a>
          <button
            onClick={() => post.bookmarked ? onRemoveBookmark(post) : onBookmark(post)}
            className={`p-2 rounded-lg transition-colors
              ${post.bookmarked
                ? 'text-brand-400 bg-brand-500/10'
                : 'text-gray-500 hover:text-brand-400 hover:bg-brand-500/10'}`}
            title={post.bookmarked ? 'Remove bookmark' : 'Bookmark'}
          >
            {post.bookmarked
              ? <BookmarkCheck className="w-4 h-4" />
              : <Bookmark className="w-4 h-4" />}
          </button>
        </div>
      </div>
    </div>
  );
}
