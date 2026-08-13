import React, { useState, useEffect } from 'react';
import { adminAPI } from '../services/api';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  LineChart, Line
} from 'recharts';
import { Users, Search, Bookmark, Database, Zap, TrendingUp, Activity } from 'lucide-react';

const StatCard = ({ icon: Icon, label, value, sub, color = 'brand' }) => (
  <div className="bg-dark-800 border border-dark-600 rounded-xl p-5">
    <div className={`w-9 h-9 rounded-lg bg-${color}-500/10 flex items-center justify-center mb-3`}>
      <Icon className={`w-4 h-4 text-${color}-400`} />
    </div>
    <div className="text-2xl font-bold text-white mb-0.5">{value}</div>
    <div className="text-sm text-gray-400">{label}</div>
    {sub && <div className="text-xs text-gray-600 mt-1">{sub}</div>}
  </div>
);

export default function AdminPage() {
  const [data,    setData]    = useState(null);
  const [loading, setLoading] = useState(true);
  const [error,   setError]   = useState('');

  useEffect(() => { load(); }, []);

  const load = async () => {
    try {
      const { data: res } = await adminAPI.getDashboard();
      setData(res.data);
    } catch {
      setError('Failed to load dashboard');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return (
    <div className="flex items-center justify-center h-full">
      <div className="animate-spin rounded-full h-10 w-10 border-2 border-brand-500 border-t-transparent" />
    </div>
  );

  if (error) return (
    <div className="p-6 text-red-400">{error}</div>
  );

  const keywordChartData = (data?.topKeywords || []).map(k => ({
    name: k.keyword.length > 12 ? k.keyword.slice(0, 12) + '…' : k.keyword,
    searches: k.count,
  }));

  const dayChartData = Object.entries(data?.searchesByDay || {})
    .sort()
    .map(([day, count]) => ({ day: day.slice(5), searches: count }));

  return (
    <div className="p-6 overflow-auto">
      <div className="max-w-6xl mx-auto">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-white mb-1">Admin Dashboard</h1>
          <p className="text-gray-500 text-sm">Platform analytics and system health</p>
        </div>

        {/* Stat cards */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
          <StatCard icon={Users}    label="Total Users"    value={data.totalUsers}    color="blue" />
          <StatCard icon={Search}   label="Total Searches" value={data.totalSearches} color="brand" />
          <StatCard icon={Bookmark} label="Bookmarks"      value={data.totalBookmarks} color="purple" />
          <StatCard icon={Activity} label="Trie Words"     value={data.trieWordCount}  color="green" />
        </div>

        {/* Cache metrics */}
        <div className="bg-dark-800 border border-dark-600 rounded-xl p-5 mb-6">
          <div className="flex items-center gap-2 mb-4">
            <Database className="w-4 h-4 text-brand-400" />
            <h2 className="font-semibold text-white">LRU Cache</h2>
            <span className="ml-auto text-xs text-gray-500 font-mono">
              {data.cacheSize}/{data.cacheCapacity} slots used
            </span>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {[
              { label: 'Hit Ratio',  value: `${data.cacheHitRatio?.toFixed(1)}%`, good: data.cacheHitRatio > 50 },
              { label: 'Cache Hits', value: data.cacheHits },
              { label: 'Misses',     value: data.cacheMisses },
              { label: 'Evictions', value: data.cacheEvictions },
            ].map(({ label, value, good }) => (
              <div key={label} className="bg-dark-700 rounded-lg p-3 text-center">
                <div className={`text-xl font-bold ${good === true ? 'text-green-400' : good === false ? 'text-red-400' : 'text-white'}`}>
                  {value}
                </div>
                <div className="text-xs text-gray-500 mt-0.5">{label}</div>
              </div>
            ))}
          </div>
          {/* Cache fill bar */}
          <div className="mt-4">
            <div className="flex justify-between text-xs text-gray-500 mb-1">
              <span>Cache utilization</span>
              <span>{((data.cacheSize / data.cacheCapacity) * 100).toFixed(0)}%</span>
            </div>
            <div className="h-1.5 bg-dark-600 rounded-full overflow-hidden">
              <div
                className="h-full bg-brand-500 rounded-full transition-all"
                style={{ width: `${(data.cacheSize / data.cacheCapacity) * 100}%` }}
              />
            </div>
          </div>
        </div>

        {/* Charts */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
          {/* Top keywords bar chart */}
          <div className="bg-dark-800 border border-dark-600 rounded-xl p-5">
            <div className="flex items-center gap-2 mb-4">
              <TrendingUp className="w-4 h-4 text-brand-400" />
              <h2 className="font-semibold text-white">Top Keywords</h2>
            </div>
            {keywordChartData.length > 0 ? (
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={keywordChartData} margin={{ top: 0, right: 0, left: -20, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#2e2e2e" />
                  <XAxis dataKey="name" tick={{ fill: '#6b7280', fontSize: 11 }} />
                  <YAxis tick={{ fill: '#6b7280', fontSize: 11 }} />
                  <Tooltip
                    contentStyle={{ background: '#1c1c1c', border: '1px solid #2e2e2e', borderRadius: 8 }}
                    labelStyle={{ color: '#f97316' }}
                  />
                  <Bar dataKey="searches" fill="#f97316" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-[220px] flex items-center justify-center text-gray-600 text-sm">
                No search data yet
              </div>
            )}
          </div>

          {/* Searches by day */}
          <div className="bg-dark-800 border border-dark-600 rounded-xl p-5">
            <div className="flex items-center gap-2 mb-4">
              <Zap className="w-4 h-4 text-brand-400" />
              <h2 className="font-semibold text-white">Search Activity (7d)</h2>
            </div>
            {dayChartData.length > 0 ? (
              <ResponsiveContainer width="100%" height={220}>
                <LineChart data={dayChartData} margin={{ top: 0, right: 0, left: -20, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#2e2e2e" />
                  <XAxis dataKey="day" tick={{ fill: '#6b7280', fontSize: 11 }} />
                  <YAxis tick={{ fill: '#6b7280', fontSize: 11 }} />
                  <Tooltip
                    contentStyle={{ background: '#1c1c1c', border: '1px solid #2e2e2e', borderRadius: 8 }}
                    labelStyle={{ color: '#f97316' }}
                  />
                  <Line type="monotone" dataKey="searches" stroke="#f97316" strokeWidth={2}
                        dot={{ fill: '#f97316', r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-[220px] flex items-center justify-center text-gray-600 text-sm">
                No activity data yet
              </div>
            )}
          </div>
        </div>

        {/* Trending keywords list */}
        {data.trendingKeywords?.length > 0 && (
          <div className="bg-dark-800 border border-dark-600 rounded-xl p-5">
            <div className="flex items-center gap-2 mb-4">
              <TrendingUp className="w-4 h-4 text-brand-400" />
              <h2 className="font-semibold text-white">Trending Now</h2>
            </div>
            <div className="grid grid-cols-2 md:grid-cols-5 gap-3">
              {data.trendingKeywords.map((kw, i) => (
                <div key={i} className="bg-dark-700 rounded-lg px-3 py-2 text-center">
                  <div className="text-xs text-gray-500 mb-0.5">#{i + 1}</div>
                  <div className="text-sm text-gray-200 font-medium truncate">{kw.keyword}</div>
                  <div className="text-xs text-brand-400 mt-0.5">{kw.count}×</div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
