import { apiClient } from './client';
import type { LocacaoRequest, LocacaoResponse } from '../types';

export const locacaoService = {
  listar: async (): Promise<LocacaoResponse[]> => {
    const res = await apiClient.get<LocacaoResponse[]>('/locacoes');
    return res.data;
  },

  buscarPorId: async (id: number): Promise<LocacaoResponse> => {
    const res = await apiClient.get<LocacaoResponse>(`/locacoes/${id}`);
    return res.data;
  },

  criar: async (data: LocacaoRequest): Promise<LocacaoResponse> => {
    const res = await apiClient.post<LocacaoResponse>('/locacoes', data);
    return res.data;
  },

  atualizar: async (id: number, data: LocacaoRequest): Promise<LocacaoResponse> => {
    const res = await apiClient.put<LocacaoResponse>(`/locacoes/${id}`, data);
    return res.data;
  },

  excluir: async (id: number): Promise<void> => {
    await apiClient.delete(`/locacoes/${id}`);
  },
};
