import React, { createContext, useContext, useState, useEffect } from 'react';
import axiosClient from '../api/axiosClient';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const savedUser = localStorage.getItem('user');
    const savedToken = localStorage.getItem('token');
    if (savedUser && savedToken) {
      try {
        setUser(JSON.parse(savedUser));
        setToken(savedToken);
        axiosClient.get('/auth/me').then((response) => {
          setUser((current) => current ? {
            ...current,
            id: response.data.id,
            email: response.data.email,
            fullName: response.data.fullName,
            role: response.data.role,
          } : current);
          localStorage.setItem('user', JSON.stringify({
            ...JSON.parse(savedUser),
            id: response.data.id,
            email: response.data.email,
            fullName: response.data.fullName,
            role: response.data.role,
          }));
        }).catch(() => {});
      } catch (e) {
        localStorage.removeItem('user');
        localStorage.removeItem('token');
      }
    }
    setLoading(false);
  }, []);

  const login = async (email, password) => {
    const response = await axiosClient.post('/auth/login', { email, password });
    const data = response.data;
    
    setToken(data.token);
    setUser(data);
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data));
    return data;
  };

  const register = async (registerData) => {
    const response = await axiosClient.post('/auth/register', registerData);
    const data = response.data;
    
    setToken(data.token);
    setUser(data);
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data));
    return data;
  };

  const logout = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  };

  const value = {
    user,
    token,
    loading,
    isAuthenticated: !!user,
    isPatient: user?.role === 'ROLE_PATIENT',
    isDoctor: user?.role === 'ROLE_DOCTOR',
    isAdmin: user?.role === 'ROLE_ADMIN',
    patientId: user?.patientId,
    doctorId: user?.doctorId,
    login,
    register,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
