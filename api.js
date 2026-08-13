import axios from 'axios';

const API_BASE = process.env.REACT_APP_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// ── Request interceptor: attach JWT ──────────────────────────────────────────
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  },
  (error) => Promise.reject(error)
);

// ── Response interceptor: auto-refresh on 401 ────────────────────────────────
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true;
      try {
        const refreshToken = localStorage.getItem('refreshToken');
        if (!refreshToken) throw new Error('No refresh token');

        const { data } = await axios.post(
          `${API_BASE}/api/auth/refresh?refreshToken=${refreshToken}`
        );
        const newToken = data.data.accessToken;
        localStorage.setItem('accessToken', newToken);
        original.headers.Authorization = `Bearer ${newToken}`;
        return api(original);
      } catch (refreshError) {
        localStorage.clear();
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  }
);

// ── Auth ─────────────────────────────────────────────────────────────────────
export const authAPI = {
  register:     (data) => api.post('/api/auth/register', data),
  login:        (data) => api.post('/api/auth/login', data),
  logout:       ()     => api.post('/api/auth/logout'),
  refreshToken: (rt)   => api.post(`/api/auth/refresh?refreshToken=${rt}`),
};

// ── Search ───────────────────────────────────────────────────────────────────
export const searchAPI = {
  search:          (params) => api.get('/api/search', { params }),
  getSuggestions:  (prefix) => api.get('/api/search/suggestions', { params: { prefix } }),
  getHistory:      ()       => api.get('/api/search/history'),
  getRecommendations: ()    => api.get('/api/search/recommendations'),
};

// ── Bookmarks ─────────────────────────────────────────────────────────────────
export const bookmarkAPI = {
  getAll:    ()         => api.get('/api/bookmarks'),
  add:       (data)     => api.post('/api/bookmarks', data),
  remove:    (postId)   => api.delete(`/api/bookmarks/${postId}`),
  check:     (postId)   => api.get(`/api/bookmarks/${postId}/check`),
};

// ── Admin ─────────────────────────────────────────────────────────────────────
export const adminAPI = {
  getDashboard: () => api.get('/api/admin/dashboard'),
};

export default api;
