import axios from "axios";

const API_BASE_URL = "/api";

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Request interceptor — attach JWT token to every request
api.interceptors.request.use(
  (config) => {
    const stored = localStorage.getItem("exam_auth");
    if (stored) {
      try {
        const auth = JSON.parse(stored);
        if (auth.token) {
          config.headers.Authorization = `Bearer ${auth.token}`;
        }
      } catch {
        // ignore parse errors
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor — handle 401 (token expired / invalid)
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Don't redirect if already on login/register pages or auth endpoints
      const url = error.config?.url || "";
      if (!url.includes("/auth/")) {
        localStorage.removeItem("exam_auth");
        // Dispatch event so React AuthContext handles the redirect gracefully
        // instead of doing a hard page reload with window.location.href
        window.dispatchEvent(new Event("auth-expired"));
      }
    }
    return Promise.reject(error);
  }
);

export default api;
