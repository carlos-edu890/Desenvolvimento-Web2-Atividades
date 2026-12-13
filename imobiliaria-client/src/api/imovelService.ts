import { apiClient } from './client';
import type { ImovelFiltroRequest, ImovelRequest, ImovelResponse } from '../types';

export const imovelService = {
  listar: async (): Promise<ImovelResponse[]> => {
    const res = await apiClient.get<ImovelResponse[]>('/imoveis');
    return res.data;
  },

  listarPaginado: async (numPagina = 0, tamanhoPagina = 4): Promise<ImovelResponse[]> => {
    const res = await apiClient.get<ImovelResponse[]>('/imoveis/paginado', {
      params: { numPagina, tamanhoPagina },
    });
    return res.data;
  },

  pesquisar: async (filtro: ImovelFiltroRequest): Promise<ImovelResponse[]> => {
    const params = Object.fromEntries(
      Object.entries(filtro).filter(([, v]) => v !== '' && v !== undefined && v !== null)
    );
    const res = await apiClient.get<ImovelResponse[]>('/imoveis/pesquisa', { params });
    return res.data;
  },

  buscarPorId: async (id: number): Promise<ImovelResponse> => {
    const res = await apiClient.get<ImovelResponse>(`/imoveis/${id}`);
    return res.data;
  },

  criar: async (data: ImovelRequest): Promise<ImovelResponse> => {
    const res = await apiClient.post<ImovelResponse>('/imoveis', data);
    return res.data;
  },

  atualizar: async (id: number, data: ImovelRequest): Promise<ImovelResponse> => {
    const res = await apiClient.put<ImovelResponse>(`/imoveis/${id}`, data);
    return res.data;
  },

  excluir: async (id: number): Promise<void> => {
    await apiClient.delete(`/imoveis/${id}`);
  },
};
