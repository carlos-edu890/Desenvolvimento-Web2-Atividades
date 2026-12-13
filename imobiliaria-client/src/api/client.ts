import axios, { AxiosError } from 'axios';
import type { ApiErrorResponse } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

let authHeader: string | null = null;

export function setBasicAuth(login: string, senha: string) {
  const token = btoa(`${login}:${senha}`);
  authHeader = `Basic ${token}`;
}

export function clearBasicAuth() {
  authHeader = null;
}

apiClient.interceptors.request.use((config) => {
  if (authHeader && !config.headers.Authorization) {
    config.headers.Authorization = authHeader;
  }
  return config;
});

export function extractApiErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const axiosErr = error as AxiosError<ApiErrorResponse>;
    const data = axiosErr.response?.data;
    if (data) {
      if (data.erros && data.erros.length > 0) {
        return data.erros
          .map((e) => (e.campo ? `${e.campo}: ${e.mensagem}` : e.mensagem))
          .join(' | ');
      }
      if (data.mensagem) return data.mensagem;
      if (data.detail) return data.detail;
      if (data.titulo) return data.titulo;
      if (data.message) return data.message;
    }
    if (axiosErr.response?.status === 401) {
      return 'Credenciais inválidas ou sessão expirada.';
    }
    if (axiosErr.response?.status === 403) {
      return 'Você não tem permissão para realizar esta operação.';
    }
    if (axiosErr.response?.status === 404) {
      return 'Recurso não encontrado.';
    }
    return axiosErr.message || 'Erro de comunicação com o servidor.';
  }
  if (error instanceof Error) return error.message;
  return 'Ocorreu um erro inesperado.';
}
