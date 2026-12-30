import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { getStoredToken, setStoredToken, sipkartApi } from "../api/client";

const AuthContext = createContext(null);

export function getPrimaryPortalPath(roles = []) {
  if (roles.includes("ROLE_ADMIN")) return "/admin";
  if (roles.includes("ROLE_SHOP_OWNER")) return "/shop";
  if (roles.includes("ROLE_DELIVERY_PARTNER")) return "/partner";
  if (roles.includes("ROLE_CUSTOMER")) return "/customer";
  return "/";
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [systemStatus, setSystemStatus] = useState(null);
  const [systemError, setSystemError] = useState(null);
  const [initializing, setInitializing] = useState(true);

  const refreshSystemStatus = useCallback(async () => {
    try {
      const status = await sipkartApi.getSystemStatus();
      setSystemStatus(status);
      setSystemError(null);
    } catch (err) {
      setSystemError(err.message || "Unable to reach SipKart backend API");
    }
  }, []);

  const loadSession = useCallback(async () => {
    const token = getStoredToken();
    if (!token) {
      setUser(null);
      setInitializing(false);
      return;
    }
    try {
      const me = await sipkartApi.me();
      setUser(me);
    } catch {
      setStoredToken(null);
      setUser(null);
    } finally {
      setInitializing(false);
    }
  }, []);

  useEffect(() => {
    refreshSystemStatus();
    loadSession();
  }, [refreshSystemStatus, loadSession]);

  const establishSession = useCallback((authResponse) => {
    if (authResponse?.accessToken) {
      setStoredToken(authResponse.accessToken);
      setUser(authResponse.user);
    }
  }, []);

  const logout = useCallback(() => {
    setStoredToken(null);
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        systemStatus,
        systemError,
        initializing,
        refreshSystemStatus,
        establishSession,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth must be used inside AuthProvider");
  }
  return ctx;
}
