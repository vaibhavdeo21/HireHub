import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/endpoints';
import { getStoredTokens, setStoredTokens } from '../api/client';
import { AuthResponse, Role, UserSummary } from '../types/api';

interface AuthContextValue {
  user: UserSummary | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<UserSummary>;
  register: (payload: {
    email: string;
    password: string;
    fullName: string;
    phone?: string;
    role: Role;
    companyName?: string;
    jobTitle?: string;
  }) => Promise<UserSummary>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserSummary | null>(null);
  const [loading, setLoading] = useState(true);

  const applyAuthResponse = (res: AuthResponse): UserSummary => {
    setStoredTokens({ accessToken: res.accessToken, refreshToken: res.refreshToken });
    setUser(res.user);
    return res.user;
  };

  const refreshUser = useCallback(async () => {
    const tokens = getStoredTokens();
    if (!tokens?.accessToken) {
      setUser(null);
      setLoading(false);
      return;
    }
    try {
      const me = await authApi.me();
      setUser(me);
    } catch {
      setStoredTokens(null);
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void refreshUser();
    const handleExpired = () => {
      setUser(null);
      setStoredTokens(null);
    };
    window.addEventListener('hireflow:auth-expired', handleExpired);
    return () => window.removeEventListener('hireflow:auth-expired', handleExpired);
  }, [refreshUser]);

  const login = async (email: string, password: string) => {
    const res = await authApi.login({ email, password });
    return applyAuthResponse(res);
  };

  const register = async (payload: {
    email: string;
    password: string;
    fullName: string;
    phone?: string;
    role: Role;
    companyName?: string;
    jobTitle?: string;
  }) => {
    const res = await authApi.register(payload);
    return applyAuthResponse(res);
  };

  const logout = async () => {
    const tokens = getStoredTokens();
    try {
      await authApi.logout(tokens?.refreshToken);
    } catch {
      // Clear local session even if server token already expired
    } finally {
      setStoredTokens(null);
      setUser(null);
    }
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
