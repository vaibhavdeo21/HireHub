import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import { ApiResponse, AuthResponse } from '../types/api';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export const TOKEN_STORAGE_KEY = 'hireflow_tokens';

export interface StoredTokens {
  accessToken: string;
  refreshToken: string;
}

export function getStoredTokens(): StoredTokens | null {
  try {
    const raw = localStorage.getItem(TOKEN_STORAGE_KEY);
    return raw ? (JSON.parse(raw) as StoredTokens) : null;
  } catch {
    return null;
  }
}

export function setStoredTokens(tokens: StoredTokens | null): void {
  if (!tokens) {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  } else {
    localStorage.setItem(TOKEN_STORAGE_KEY, JSON.stringify(tokens));
  }
}

export const apiClient = axios.create({
  baseURL: BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

let refreshPromise: Promise<StoredTokens | null> | null = null;

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const tokens = getStoredTokens();
  if (tokens?.accessToken && config.headers) {
    config.headers.Authorization = `Bearer ${tokens.accessToken}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined;
    if (
      error.response?.status === 401 &&
      original &&
      !original._retry &&
      !original.url?.includes('/auth/login') &&
      !original.url?.includes('/auth/register') &&
      !original.url?.includes('/auth/refresh')
    ) {
      original._retry = true;
      const tokens = getStoredTokens();
      if (!tokens?.refreshToken) {
        setStoredTokens(null);
        return Promise.reject(error);
      }

      if (!refreshPromise) {
        refreshPromise = axios
          .post<ApiResponse<AuthResponse>>(`${BASE_URL}/auth/refresh`, {
            refreshToken: tokens.refreshToken,
          })
          .then((res) => {
            const nextTokens: StoredTokens = {
              accessToken: res.data.data.accessToken,
              refreshToken: res.data.data.refreshToken,
            };
            setStoredTokens(nextTokens);
            return nextTokens;
          })
          .catch(() => {
            setStoredTokens(null);
            window.dispatchEvent(new Event('hireflow:auth-expired'));
            return null;
          })
          .finally(() => {
            refreshPromise = null;
          });
      }

      const refreshed = await refreshPromise;
      if (refreshed && original.headers) {
        original.headers.Authorization = `Bearer ${refreshed.accessToken}`;
        return apiClient(original);
      }
    }
    return Promise.reject(error);
  }
);

export function extractErrorMessage(err: unknown, fallback = 'Something went wrong.'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as ApiResponse<{ fieldErrors?: Record<string, string> }> | undefined;
    if (data?.data?.fieldErrors) {
      const first = Object.values(data.data.fieldErrors)[0];
      if (first) return first;
    }
    if (data?.message) return data.message;
  }
  if (err instanceof Error) return err.message;
  return fallback;
}
