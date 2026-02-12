import React, { createContext, useContext, useState, useCallback, useEffect } from "react";
import { User, AuthState, Role } from "@/types";
import { authApi } from "@/api/authApi";
import axios from "axios";

interface AuthContextType extends AuthState {
  login: (username: string, password: string, role: Role) => Promise<{ success: boolean; error?: string }>;
  register: (userData: Partial<User> & { password: string }) => Promise<{ success: boolean; error?: string }>;
  logout: () => void;
  verifySuperAdmin: (username: string, password: string) => Promise<boolean>;
  createAdmin: (username: string, email: string, tempPassword: string) => Promise<{ success: boolean; error?: string }>;
  forceChangePassword: (newPassword: string) => Promise<void>;
  allUsers: User[];
  addUser: (user: User) => void;
  fetchUsers: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

// Store super admin credentials temporarily for create-admin flow
let _saUser = "";
let _saPass = "";

// Decode JWT payload and check if expired (client-side, no signature verification)
function isTokenExpired(token: string): boolean {
  try {
    const payload = JSON.parse(atob(token.split(".")[1]));
    // exp is in seconds, Date.now() in ms
    return payload.exp * 1000 < Date.now();
  } catch {
    return true; // malformed token = treat as expired
  }
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [authState, setAuthState] = useState<AuthState>(() => {
    const stored = localStorage.getItem("exam_auth");
    if (stored) {
      try {
        const parsed = JSON.parse(stored);
        // If the token is expired, clear it immediately
        if (parsed.token && isTokenExpired(parsed.token)) {
          localStorage.removeItem("exam_auth");
          return { user: null, token: null, isAuthenticated: false };
        }
        return parsed;
      } catch {
        return { user: null, token: null, isAuthenticated: false };
      }
    }
    return { user: null, token: null, isAuthenticated: false };
  });

  const [users, setUsers] = useState<User[]>([]);

  useEffect(() => {
    localStorage.setItem("exam_auth", JSON.stringify(authState));
  }, [authState]);

  // Listen for auth-expired events from the axios 401 interceptor
  useEffect(() => {
    const handleAuthExpired = () => {
      setAuthState({ user: null, token: null, isAuthenticated: false });
      localStorage.removeItem("exam_auth");
    };
    window.addEventListener("auth-expired", handleAuthExpired);
    return () => window.removeEventListener("auth-expired", handleAuthExpired);
  }, []);

  // Fetch all users when authenticated as admin
  const fetchUsers = useCallback(async () => {
    try {
      const res = await authApi.getAllUsers();
      const data = res.data.data as User[];
      setUsers(data);
    } catch {
      // ignore
    }
  }, []);

  useEffect(() => {
    if (authState.isAuthenticated && (authState.user?.role === "admin" || authState.user?.role === "superadmin")) {
      fetchUsers();
    }
  }, [authState.isAuthenticated, authState.user?.role, fetchUsers]);

  const login = useCallback(async (username: string, password: string, role: Role): Promise<{ success: boolean; error?: string }> => {
    try {
      const res = await authApi.login(username, password, role);
      const data = res.data.data;
      const user: User = {
        id: data.id,
        username: data.username,
        email: data.email,
        displayName: data.displayName,
        firstName: data.firstName,
        lastName: data.lastName,
        nickname: data.nickname,
        website: data.website,
        bio: data.bio,
        role: data.role as Role,
        mustChangePassword: data.mustChangePassword,
      };
      const newState = { user, token: data.token, isAuthenticated: true };
      setAuthState(newState);
      localStorage.setItem("exam_auth", JSON.stringify(newState));
      return { success: true };
    } catch (err: unknown) {
      const msg = axios.isAxiosError(err) ? err.response?.data?.message || "Login failed." : "Login failed.";
      return { success: false, error: msg };
    }
  }, []);

  const register = useCallback(async (userData: Partial<User> & { password: string }): Promise<{ success: boolean; error?: string }> => {
    try {
      const res = await authApi.register({
        username: userData.username!,
        email: userData.email!,
        password: userData.password,
        firstName: userData.firstName!,
        lastName: userData.lastName!,
        displayName: userData.displayName,
        nickname: userData.nickname,
        website: userData.website,
        bio: userData.bio,
      });
      const data = res.data.data;
      const user: User = {
        id: data.id,
        username: data.username,
        email: data.email,
        displayName: data.displayName,
        firstName: data.firstName,
        lastName: data.lastName,
        nickname: data.nickname,
        website: data.website,
        bio: data.bio,
        role: data.role as Role,
        mustChangePassword: data.mustChangePassword,
      };
      const newState = { user, token: data.token, isAuthenticated: true };
      setAuthState(newState);
      localStorage.setItem("exam_auth", JSON.stringify(newState));
      return { success: true };
    } catch (err: unknown) {
      const msg = axios.isAxiosError(err) ? err.response?.data?.message || "Registration failed." : "Registration failed.";
      return { success: false, error: msg };
    }
  }, []);

  const logout = useCallback(() => {
    setAuthState({ user: null, token: null, isAuthenticated: false });
    localStorage.removeItem("exam_auth");
  }, []);

  const verifySuperAdmin = useCallback(async (username: string, password: string): Promise<boolean> => {
    try {
      const res = await authApi.verifySuperAdmin(username, password);
      const valid = res.data.data;
      if (valid) {
        _saUser = username;
        _saPass = password;
      }
      return valid;
    } catch {
      return false;
    }
  }, []);

  const createAdmin = useCallback(async (username: string, email: string, tempPassword: string): Promise<{ success: boolean; error?: string }> => {
    try {
      await authApi.createAdmin({
        superAdminUsername: _saUser,
        superAdminPassword: _saPass,
        username,
        email,
        tempPassword,
      });
      _saUser = "";
      _saPass = "";
      // Refresh user list
      await fetchUsers();
      return { success: true };
    } catch (err: unknown) {
      const msg = axios.isAxiosError(err) ? err.response?.data?.message || "Failed to create admin." : "Failed to create admin.";
      return { success: false, error: msg };
    }
  }, [fetchUsers]);

  const forceChangePassword = useCallback(async (newPassword: string) => {
    try {
      await authApi.changePassword(newPassword);
      setAuthState(prev => ({
        ...prev,
        user: prev.user ? { ...prev.user, mustChangePassword: false } : null,
      }));
    } catch {
      // ignore
    }
  }, []);

  const addUser = useCallback((user: User) => {
    setUsers(prev => [...prev, user]);
  }, []);

  return (
    <AuthContext.Provider value={{
      ...authState,
      login, register, logout, verifySuperAdmin, createAdmin,
      forceChangePassword, allUsers: users, addUser, fetchUsers,
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
