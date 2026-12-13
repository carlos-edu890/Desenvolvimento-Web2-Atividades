import React, { createContext, useContext, useState } from 'react';
import { authenticateWithBasic, type AuthenticatedUser } from '../api/authService';
import { clearBasicAuth } from '../api/client';
import type { Role } from '../types';

interface AuthContextValue {
  user: AuthenticatedUser | null;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  hasRole: (...roles: Role[]) => boolean;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthenticatedUser | null>(null);

  const login = async (username: string, password: string) => {
    const authenticated = await authenticateWithBasic(username, password);
    setUser(authenticated);
  };

  const logout = () => {
    clearBasicAuth();
    setUser(null);
  };

  const hasRole = (...roles: Role[]) => {
    if (!user) return false;
    return roles.some((role) => user.roles.includes(role));
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth deve ser usado dentro de AuthProvider');
  return ctx;
}
