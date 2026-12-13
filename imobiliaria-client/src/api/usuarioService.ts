import { apiClient } from './client';
import type {
  AtualizarPerfisRequest,
  PerfilResponse,
  UsuarioAdminRequest,
  UsuarioResponse,
} from '../types';

export const usuarioService = {
  listar: async (): Promise<UsuarioResponse[]> => {
    const res = await apiClient.get<UsuarioResponse[]>('/usuarios');
    return res.data;
  },

  buscarPorId: async (id: number): Promise<UsuarioResponse> => {
    const res = await apiClient.get<UsuarioResponse>(`/usuarios/${id}`);
    return res.data;
  },

  criar: async (data: UsuarioAdminRequest): Promise<UsuarioResponse> => {
    const res = await apiClient.post<UsuarioResponse>('/usuarios', data);
    return res.data;
  },

  atualizarPerfis: async (
    id: number,
    data: AtualizarPerfisRequest
  ): Promise<UsuarioResponse> => {
    const res = await apiClient.put<UsuarioResponse>(`/usuarios/${id}/perfis`, data);
    return res.data;
  },

  excluir: async (id: number): Promise<void> => {
    await apiClient.delete(`/usuarios/${id}`);
  },

  listarPerfis: async (): Promise<PerfilResponse[]> => {
    const res = await apiClient.get<PerfilResponse[]>('/perfis');
    return res.data;
  },
};
