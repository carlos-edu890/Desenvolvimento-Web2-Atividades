import axios from 'axios';
import { apiClient, clearBasicAuth, setBasicAuth } from './client';
import type { Role, UsuarioCadastroPublicoRequest, UsuarioResponse } from '../types';

export interface AuthenticatedUser {
  login: string;
  roles: Role[];
  clienteId?: number | null;
}

export async function authenticateWithBasic(
  login: string,
  senha: string
): Promise<AuthenticatedUser> {
  setBasicAuth(login, senha);

  try {
    // 1. Try ADMIN endpoint (/usuarios)
    try {
      const res = await apiClient.get<UsuarioResponse[]>('/usuarios');
      const found = res.data.find((u) => u.login === login);
      const roles = (found?.perfis as Role[]) || ['ADMIN'];
      return {
        login,
        roles,
        clienteId: found?.clienteId ?? null,
      };
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 401) {
        throw err;
      }
      // 403 -> not ADMIN, continue probing
    }

    // 2. Try ATENDENTE endpoint (/clientes)
    try {
      await apiClient.get('/clientes');
      return { login, roles: ['ATENDENTE'] };
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 401) {
        throw err;
      }
    }

    // 3. Try CLIENTE endpoint (/imoveis)
    await apiClient.get('/imoveis');
    return { login, roles: ['CLIENTE'] };
  } catch (err) {
    clearBasicAuth();
    throw err;
  }
}

export async function registerPublicUser(
  payload: UsuarioCadastroPublicoRequest
): Promise<UsuarioResponse> {
  const res = await apiClient.post<UsuarioResponse>('/usuarios/cadastrar', payload);
  return res.data;
}
