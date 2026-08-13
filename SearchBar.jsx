import React, { useState, useRef, useEffect, useCallback } from 'react';
import { Search, X, TrendingUp } from 'lucide-react';
import { searchAPI } from '../../services/api';

export default function SearchBar({ onSearch, loading }) {
  const [keyword,     setKeyword]     = useState('');
  const [subreddit,   setSubreddit]   = useState('');
  const [author,      setAuthor]      = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [activeTab,   setActiveTab]   = useState('keyword'); // keyword | subreddit | author

  const debounceRef = useRef(null);
  const inputRef    = useRef(null);

  const fetchSuggestions = useCallback(async (prefix) => {
    if (!prefix || prefix.length < 2) { setSuggestions([]); return; }
    try {
      const { data } = await searchAPI.getSuggestions(prefix);
      setSuggestions(data.data || []);
    } catch { setSuggestions([]); }
  }, []);

  const handleKeywordChange = (e) => {
    const val = e.target.value;
    setKeyword(val);
    clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => fetchSuggestions(val), 250);
    setShowSuggestions(true);
  };

  const handleSubmit = (e) => {
    e?.preventDefault();
    setShowSuggestions(false);
    onSearch({ keyword, subreddit, author });
  };

  const selectSuggestion = (s) => {
    setKeyword(s);
    setSuggestions([]);
    setShowSuggestions(false);
    onSearch({ keyword: s, subreddit, author });
  };

  const clear = () => {
    setKeyword(''); setSubreddit(''); setAuthor('');
    setSuggestions([]);
    inputRef.current?.focus();
  };

  useEffect(() => () => clearTimeout(debounceRef.current), []);

  const tabs = [
    { id: 'keyword',   label: 'Keyword' },
    { id: 'subreddit', label: 'Subreddit' },
    { id: 'author',    label: 'Author' },
  ];

  return (
    <div className="w-full">
      {/* Mode tabs */}
      <div className="flex gap-1 mb-3">
        {tabs.map(({ id, label }) => (
          <button
            key={id}
            onClick={() => setActiveTab(id)}
            className={`px-3 py-1.5 rounded-lg text-xs font-medium transition-colors
              ${activeTab === id
                ? 'bg-brand-500 text-white'
                : 'text-gray-500 hover:text-gray-300 hover:bg-dark-700'}`}
          >
            {label}
          </button>
        ))}
      </div>

      <form onSubmit={handleSubmit} className="relative">
        <div className="flex gap-2">
          {/* Main search input */}
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500" />
            {activeTab === 'keyword' && (
              <input
                ref={inputRef}
                value={keyword}
                onChange={handleKeywordChange}
                onFocus={() => setShowSuggestions(true)}
                onBlur={() => setTimeout(() => setShowSuggestions(false), 150)}
                placeholder="Search Reddit…"
                className="w-full bg-dark-700 border border-dark-500 rounded-xl pl-9 pr-8 py-3
                           text-gray-100 placeholder-gray-600 text-sm
                           focus:outline-none focus:border-brand-500 transition-colors"
              />
            )}
            {activeTab === 'subreddit' && (
              <input
                value={subreddit}
                onChange={e => setSubreddit(e.target.value)}
                placeholder="e.g. MachineLearning"
                className="w-full bg-dark-700 border border-dark-500 rounded-xl pl-9 pr-8 py-3
                           text-gray-100 placeholder-gray-600 text-sm
                           focus:outline-none focus:border-brand-500 transition-colors"
              />
            )}
            {activeTab === 'author' && (
              <input
                value={author}
                onChange={e => setAuthor(e.target.value)}
                placeholder="e.g. spez"
                className="w-full bg-dark-700 border border-dark-500 rounded-xl pl-9 pr-8 py-3
                           text-gray-100 placeholder-gray-600 text-sm
                           focus:outline-none focus:border-brand-500 transition-colors"
              />
            )}
            {(keyword || subreddit || author) && (
              <button type="button" onClick={clear}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-300">
                <X className="w-4 h-4" />
              </button>
            )}

            {/* Autocomplete dropdown */}
            {showSuggestions && suggestions.length > 0 && (
              <div className="absolute top-full mt-1 w-full bg-dark-700 border border-dark-500
                              rounded-xl overflow-hidden shadow-xl z-50 animate-fade-in">
                {suggestions.map((s, i) => (
                  <button
                    key={i}
                    type="button"
                    onMouseDown={() => selectSuggestion(s)}
                    className="w-full flex items-center gap-2 px-4 py-2.5 text-sm text-left
                               text-gray-300 hover:bg-dark-600 transition-colors"
                  >
                    <TrendingUp className="w-3.5 h-3.5 text-brand-400 flex-shrink-0" />
                    {s}
                  </button>
                ))}
              </div>
            )}
          </div>

          {/* Search button */}
          <button
            type="submit"
            disabled={loading}
            className="px-5 py-3 bg-brand-500 hover:bg-brand-600 disabled:opacity-50
                       text-white font-medium rounded-xl text-sm transition-colors flex-shrink-0"
          >
            {loading ? (
              <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
            ) : 'Search'}
          </button>
        </div>
      </form>
    </div>
  );
}
