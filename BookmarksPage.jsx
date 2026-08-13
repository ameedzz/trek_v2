import React, { useState, useEffect } from 'react';
import { bookmarkAPI } from '../services/api';
import { Bookmark, ArrowUp, MessageSquare, ExternalLink, Trash2, Clock } from 'lucide-react';

export default function BookmarksPage() {
  const [bookmarks, setBookmarks] = useState([]);
  const [loading,   setLoading]   = useState(true);
  const [error,     setError]     = useState('');

  useEffect(() => { load(); }, []);

  const load = async () => {
    setLoading(true);
    try {
      const { data } = await bookmarkAPI.getAll();
      setBookmarks(data.data || []);
    } catch {
      setError('Failed to load bookmarks');
    } finally {
      setLoading(false);
    }
  };

  const remove = async (postId) => {
    try {
      await bookmarkAPI.remove(postId);
      setBookmarks(prev => prev.filter(b => b.redditPostId !== postId));
    } catch {
      setError('Failed to remove bookmark');
    }
  };

  const ago = (utc) => {
    const diff = Math.floor(Date.now() / 1000 - utc);
    if (diff < 3600)  return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
  };

  return (
    <div className="p-6 max-w-3xl mx-auto">
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-white mb-1">Bookmarks</h1>
        <p className="text-gray-500 text-sm">{bookmarks.length} saved post{bookmarks.length !== 1 ? 's' : ''}</p>
      </div>

      {error && (
        <div className="bg-red-500/10 border border-red-500/20 rounded-xl px-4 py-3 text-red-400 text-sm mb-4">
          {error}
        </div>
      )}

      {loading ? (
        <div className="flex items-center justify-center py-16">
          <div className="animate-spin rounded-full h-8 w-8 border-2 border-brand-500 border-t-transparent" />
        </div>
      ) : bookmarks.length === 0 ? (
        <div className="text-center py-16">
          <div className="w-16 h-16 bg-dark-700 rounded-2xl flex items-center justify-center mx-auto mb-4">
            <Bookmark className="w-8 h-8 text-gray-600" />
          </div>
          <h2 className="text-gray-400 font-medium mb-1">No bookmarks yet</h2>
          <p className="text-gray-600 text-sm">Save posts from search results to see them here.</p>
        </div>
      ) : (
        <div className="space-y-3">
          {bookmarks.map(b => (
            <div key={b.id}
                 className="bg-dark-800 border border-dark-600 rounded-xl p-4 hover:border-dark-500 transition-colors">
              <div className="flex items-start justify-between gap-3">
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 text-xs text-gray-500 mb-1.5">
                    <span className="text-brand-400 font-medium">r/{b.subreddit}</span>
                    <span>·</span>
                    <span>u/{b.author}</span>
                    <span>·</span>
                    <Clock className="w-3 h-3" />
                    <span>{ago(b.createdUtc)}</span>
                  </div>
                  <h3 className="text-sm font-medium text-gray-100 leading-snug mb-3 line-clamp-2">
                    {b.postTitle}
                  </h3>
                  <div className="flex items-center gap-4 text-xs text-gray-500">
                    <span className="flex items-center gap-1">
                      <ArrowUp className="w-3.5 h-3.5 text-brand-400" />
                      {b.upvotes?.toLocaleString()}
                    </span>
                    <span className="flex items-center gap-1">
                      <MessageSquare className="w-3.5 h-3.5" />
                      {b.commentCount?.toLocaleString()}
                    </span>
                    <span className="text-gray-600">
                      Saved {new Date(b.bookmarkedAt).toLocaleDateString()}
                    </span>
                  </div>
                </div>
                <div className="flex flex-col gap-2 flex-shrink-0">
                  <a href={b.postUrl} target="_blank" rel="noopener noreferrer"
                     className="p-2 text-gray-500 hover:text-gray-300 hover:bg-dark-600 rounded-lg transition-colors">
                    <ExternalLink className="w-4 h-4" />
                  </a>
                  <button onClick={() => remove(b.redditPostId)}
                          className="p-2 text-gray-500 hover:text-red-400 hover:bg-red-500/10 rounded-lg transition-colors">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
