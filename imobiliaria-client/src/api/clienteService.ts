import { apiClient } from './client';
import type { ClienteRequest, ClienteResponse } from '../types';

export const clienteService = {
  listar: async (): Promise<ClienteResponse[]> => {
    const res = await apiClient.get<ClienteResponse[]>('/clientes');
    return res.data;
  },

  buscarPorId: async (id: number): Promise<ClienteResponse> => {
    const res = await apiClient.get<ClienteResponse>(`/clientes/${id}`);
    return res.data;
  },

  criar: async (data: ClienteRequest): Promise<ClienteResponse> => {
    const res = await apiClient.post<ClienteResponse>('/clientes', data);
    return res.data;
  },

  atualizar: async (id: number, data: ClienteRequest): Promise<ClienteResponse> => {
    const res = await apiClient.put<ClienteResponse>(`/clientes/${id}`, data);
    return res.data;
  },

  excluir: async (id: number): Promise<void> => {
    await apiClient.delete(`/clientes/${id}`);
  },
};
