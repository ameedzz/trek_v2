import React, { useState, useEffect } from 'react';
import SearchBar from '../components/search/SearchBar';
import PostCard from '../components/search/PostCard';
import { searchAPI, bookmarkAPI } from '../services/api';
import { Sparkles, Clock, TrendingUp, ChevronRight } from 'lucide-react';

export default function SearchPage() {
  const [results,         setResults]         = useState([]);
  const [loading,         setLoading]         = useState(false);
  const [error,           setError]           = useState('');
  const [hasSearched,     setHasSearched]     = useState(false);
  const [history,         setHistory]         = useState([]);
  const [recommendations, setRecommendations] = useState(null);

  useEffect(() => {
    loadSidebar();
  }, []);

  const loadSidebar = async () => {
    try {
      const [histRes, recRes] = await Promise.all([
        searchAPI.getHistory(),
        searchAPI.getRecommendations(),
      ]);
      setHistory(histRes.data.data?.slice(0, 8) || []);
      setRecommendations(recRes.data.data || null);
    } catch {}
  };

  const handleSearch = async (params) => {
    const { keyword, subreddit, author } = params;
    if (!keyword && !subreddit && !author) return;
    setLoading(true);
    setError('');
    try {
      const { data } = await searchAPI.search({ keyword, subreddit, author });
      setResults(data.data || []);
      setHasSearched(true);
      loadSidebar(); // refresh history
    } catch (err) {
      setError(err.response?.data?.error || 'Search failed. Try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleBookmark = async (post) => {
    try {
      await bookmarkAPI.add({
        redditPostId: post.redditId,
        postTitle:    post.title,
        subreddit:    post.subreddit,
        author:       post.author,
        upvotes:      post.upvotes,
        commentCount: post.commentCount,
        postUrl:      post.url,
        createdUtc:   post.createdUtc,
      });
      setResults(prev => prev.map(p =>
        p.redditId === post.redditId ? { ...p, bookmarked: true } : p
      ));
    } catch (err) {
      if (err.response?.status === 409) {
        setResults(prev => prev.map(p =>
          p.redditId === post.redditId ? { ...p, bookmarked: true } : p
        ));
      }
    }
  };

  const handleRemoveBookmark = async (post) => {
    try {
      await bookmarkAPI.remove(post.redditId);
      setResults(prev => prev.map(p =>
        p.redditId === post.redditId ? { ...p, bookmarked: false } : p
      ));
    } catch {}
  };

  return (
    <div className="flex h-full">
      {/* Main */}
      <div className="flex-1 overflow-auto p-6">
        <div className="max-w-2xl mx-auto">
          {/* Header */}
          <div className="mb-6">
            <h1 className="text-2xl font-bold text-white mb-1">Reddit Search</h1>
            <p className="text-gray-500 text-sm">
              Ranked results · Trie autocomplete · LRU cache
            </p>
          </div>

          <SearchBar onSearch={handleSearch} loading={loading} />

          {/* Error */}
          {error && (
            <div className="mt-4 bg-red-500/10 border border-red-500/20 rounded-xl px-4 py-3
                            text-red-400 text-sm">
              {error}
            </div>
          )}

          {/* Results */}
          {hasSearched && !loading && (
            <div className="mt-5">
              <div className="flex items-center justify-between mb-3">
                <span className="text-sm text-gray-400">
                  {results.length} results
                  {results.length > 0 && (
                    <span className="ml-2 text-xs text-brand-400">ranked by score</span>
                  )}
                </span>
              </div>
              {results.length === 0 ? (
                <div className="text-center py-12 text-gray-600">
                  <p>No results found. Try a different search.</p>
                </div>
              ) : (
                <div className="space-y-3">
                  {results.map(post => (
                    <PostCard
                      key={post.redditId}
                      post={post}
                      onBookmark={handleBookmark}
                      onRemoveBookmark={handleRemoveBookmark}
                    />
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Empty state */}
          {!hasSearched && !loading && (
            <div className="mt-12 text-center">
              <div className="w-16 h-16 bg-brand-500/10 rounded-2xl flex items-center justify-center
                              mx-auto mb-4">
                <Sparkles className="w-8 h-8 text-brand-400" />
              </div>
              <h2 className="text-gray-300 font-medium mb-1">Start exploring Reddit</h2>
              <p className="text-gray-600 text-sm">
                Search by keyword, subreddit, or author. Results are ranked and cached.
              </p>
            </div>
          )}
        </div>
      </div>

      {/* Sidebar */}
      <aside className="w-64 border-l border-dark-600 overflow-auto p-4 hidden lg:block">
        {/* Recent searches */}
        {history.length > 0 && (
          <div className="mb-6">
            <div className="flex items-center gap-2 text-xs font-medium text-gray-500 mb-3 uppercase tracking-wider">
              <Clock className="w-3 h-3" />
              Recent
            </div>
            <div className="space-y-1">
              {history.map((h, i) => (
                <button
                  key={i}
                  onClick={() => handleSearch({ keyword: h.keyword })}
                  className="w-full text-left px-3 py-2 rounded-lg text-sm text-gray-400
                             hover:text-gray-100 hover:bg-dark-700 transition-colors truncate"
                >
                  {h.keyword}
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Recommendations */}
        {recommendations && (
          <>
            {recommendations.keywords?.length > 0 && (
              <div className="mb-6">
                <div className="flex items-center gap-2 text-xs font-medium text-gray-500 mb-3 uppercase tracking-wider">
                  <TrendingUp className="w-3 h-3" />
                  Suggested
                </div>
                <div className="space-y-1">
                  {recommendations.keywords.slice(0, 5).map((kw, i) => (
                    <button
                      key={i}
                      onClick={() => handleSearch({ keyword: kw })}
                      className="w-full text-left px-3 py-2 rounded-lg text-sm text-gray-400
                                 hover:text-gray-100 hover:bg-dark-700 transition-colors flex items-center gap-2"
                    >
                      <ChevronRight className="w-3 h-3 text-brand-400 flex-shrink-0" />
                      <span className="truncate">{kw}</span>
                    </button>
                  ))}
                </div>
              </div>
            )}

            {recommendations.subreddits?.length > 0 && (
              <div>
                <div className="text-xs font-medium text-gray-500 mb-3 uppercase tracking-wider">
                  Subreddits
                </div>
                <div className="space-y-1">
                  {recommendations.subreddits.map((sr, i) => (
                    <button
                      key={i}
                      onClick={() => handleSearch({ subreddit: sr })}
                      className="w-full text-left px-3 py-2 rounded-lg text-sm text-brand-400
                                 hover:bg-brand-500/10 transition-colors truncate"
                    >
                      r/{sr}
                    </button>
                  ))}
                </div>
              </div>
            )}
          </>
        )}
      </aside>
    </div>
  );
}
