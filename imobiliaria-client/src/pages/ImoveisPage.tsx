import React, { useEffect, useState } from 'react';
import { ChevronLeft, ChevronRight, Pencil, Plus, Search, Trash2 } from 'lucide-react';
import { imovelService } from '../api/imovelService';
import { extractApiErrorMessage } from '../api/client';
import { validateImovel } from '../utils/validators';
import { useAuth } from '../context/AuthContext';
import type { ImovelFiltroRequest, ImovelRequest, ImovelResponse } from '../types';
import { Alert } from '../components/Alert';
import { Modal } from '../components/Modal';

const EMPTY_IMOVEL: ImovelRequest = {
  tipoImovel: '',
  endereco: '',
  cep: '',
  dormitorios: 1,
  banheiros: 1,
  suites: 0,
  metragem: 50,
  valorAluguelSug: 1000,
  obs: '',
};

export function ImoveisPage() {
  const { hasRole } = useAuth();
  const canEdit = hasRole('ADMIN', 'ATENDENTE');

  const [imoveis, setImoveis] = useState<ImovelResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  // Pagination & Search
  const [paginado, setPaginado] = useState(false);
  const [numPagina, setNumPagina] = useState(0);
  const [tamanhoPagina] = useState(4);
  const [filtro, setFiltro] = useState<ImovelFiltroRequest>({
    tipoImovel: '',
    endereco: '',
    cep: '',
  });

  // Modal Form
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<ImovelRequest>(EMPTY_IMOVEL);
  const [formError, setFormError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const loadImoveis = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = paginado
        ? await imovelService.listarPaginado(numPagina, tamanhoPagina)
        : await imovelService.listar();
      setImoveis(data);
    } catch (err) {
      setError(extractApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadImoveis();
  }, [paginado, numPagina]);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const data = await imovelService.pesquisar(filtro);
      setImoveis(data);
    } catch (err) {
      setError(extractApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_IMOVEL);
    setFormError(null);
    setModalOpen(true);
  };

  const openEdit = (imovel: ImovelResponse) => {
    setEditingId(imovel.id);
    setForm({
      tipoImovel: imovel.tipoImovel,
      endereco: imovel.endereco,
      cep: imovel.cep,
      dormitorios: imovel.dormitorios,
      banheiros: imovel.banheiros,
      suites: imovel.suites,
      metragem: imovel.metragem,
      valorAluguelSug: imovel.valorAluguelSug,
      obs: imovel.obs || '',
    });
    setFormError(null);
    setModalOpen(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    const validationErr = validateImovel(form);
    if (validationErr) {
      setFormError(validationErr);
      return;
    }

    setSaving(true);
    try {
      if (editingId) {
        await imovelService.atualizar(editingId, form);
        setSuccess('Imóvel atualizado com sucesso!');
      } else {
        await imovelService.criar(form);
        setSuccess('Imóvel cadastrado com sucesso!');
      }
      setModalOpen(false);
      await loadImoveis();
    } catch (err) {
      setFormError(extractApiErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Deseja realmente excluir este imóvel?')) return;
    setError(null);
    setSuccess(null);
    try {
      await imovelService.excluir(id);
      setSuccess('Imóvel excluído com sucesso!');
      await loadImoveis();
    } catch (err) {
      setError(extractApiErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Imóveis</h1>
          <p className="text-sm text-slate-500">
            Consulta, pesquisa filtrada, paginação e cadastro de imóveis
          </p>
        </div>
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => {
              setPaginado(!paginado);
              setNumPagina(0);
            }}
            className={`rounded-lg border px-3 py-2 text-sm font-medium ${
              paginado
                ? 'border-indigo-600 bg-indigo-50 text-indigo-700'
                : 'border-slate-300 bg-white text-slate-700 hover:bg-slate-50'
            }`}
          >
            {paginado ? 'Paginação: Ativa' : 'Paginação: Inativa'}
          </button>
          {canEdit && (
            <button
              type="button"
              onClick={openCreate}
              className="flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700"
            >
              <Plus className="h-4 w-4" />
              Novo Imóvel
            </button>
          )}
        </div>
      </div>

      {error && <Alert type="error" message={error} onClose={() => setError(null)} />}
      {success && <Alert type="success" message={success} onClose={() => setSuccess(null)} />}

      <form
        onSubmit={handleSearch}
        className="grid gap-3 rounded-xl border border-slate-200 bg-white p-4 sm:grid-cols-4"
      >
        <input
          type="text"
          placeholder="Tipo (ex: Apartamento)"
          value={filtro.tipoImovel || ''}
          onChange={(e) => setFiltro({ ...filtro, tipoImovel: e.target.value })}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
        />
        <input
          type="text"
          placeholder="Endereço"
          value={filtro.endereco || ''}
          onChange={(e) => setFiltro({ ...filtro, endereco: e.target.value })}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
        />
        <input
          type="text"
          placeholder="CEP"
          value={filtro.cep || ''}
          onChange={(e) => setFiltro({ ...filtro, cep: e.target.value })}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
        />
        <div className="flex gap-2">
          <button
            type="submit"
            className="flex flex-1 items-center justify-center gap-1.5 rounded-lg bg-slate-900 px-3 py-2 text-sm font-medium text-white hover:bg-slate-800"
          >
            <Search className="h-4 w-4" />
            Pesquisar
          </button>
          <button
            type="button"
            onClick={() => {
              setFiltro({ tipoImovel: '', endereco: '', cep: '' });
              loadImoveis();
            }}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-700 hover:bg-slate-50"
          >
            Limpar
          </button>
        </div>
      </form>

      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">ID</th>
                <th className="px-4 py-3">Tipo</th>
                <th className="px-4 py-3">Endereço</th>
                <th className="px-4 py-3">CEP</th>
                <th className="px-4 py-3">Detalhes</th>
                <th className="px-4 py-3">Aluguel Sug.</th>
                {canEdit && <th className="px-4 py-3 text-right">Ações</th>}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {loading ? (
                <tr>
                  <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                    Carregando imóveis...
                  </td>
                </tr>
              ) : imoveis.length === 0 ? (
                <tr>
                  <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                    Nenhum imóvel encontrado.
                  </td>
                </tr>
              ) : (
                imoveis.map((imovel) => (
                  <tr key={imovel.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-900">#{imovel.id}</td>
                    <td className="px-4 py-3">{imovel.tipoImovel}</td>
                    <td className="px-4 py-3">{imovel.endereco}</td>
                    <td className="px-4 py-3">{imovel.cep}</td>
                    <td className="px-4 py-3 text-xs text-slate-600">
                      {imovel.dormitorios} dorm · {imovel.banheiros} ban · {imovel.suites} suítes ·{' '}
                      {imovel.metragem}m²
                    </td>
                    <td className="px-4 py-3 font-medium text-emerald-700">
                      R$ {Number(imovel.valorAluguelSug).toFixed(2)}
                    </td>
                    {canEdit && (
                      <td className="px-4 py-3 text-right">
                        <div className="inline-flex gap-2">
                          <button
                            type="button"
                            onClick={() => openEdit(imovel)}
                            className="rounded p-1 text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                            title="Editar"
                          >
                            <Pencil className="h-4 w-4" />
                          </button>
                          <button
                            type="button"
                            onClick={() => handleDelete(imovel.id)}
                            className="rounded p-1 text-slate-500 hover:bg-red-50 hover:text-red-600"
                            title="Excluir"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
                      </td>
                    )}
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {paginado && (
          <div className="flex items-center justify-between border-t border-slate-200 px-4 py-3">
            <span className="text-sm text-slate-600">Página {numPagina + 1}</span>
            <div className="flex gap-2">
              <button
                type="button"
                disabled={numPagina === 0}
                onClick={() => setNumPagina((p) => Math.max(0, p - 1))}
                className="flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm disabled:opacity-40"
              >
                <ChevronLeft className="h-4 w-4" /> Anterior
              </button>
              <button
                type="button"
                disabled={imoveis.length < tamanhoPagina}
                onClick={() => setNumPagina((p) => p + 1)}
                className="flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm disabled:opacity-40"
              >
                Próxima <ChevronRight className="h-4 w-4" />
              </button>
            </div>
          </div>
        )}
      </div>

      <Modal
        open={modalOpen}
        title={editingId ? 'Editar Imóvel' : 'Novo Imóvel'}
        onClose={() => setModalOpen(false)}
      >
        {formError && (
          <div className="mb-4">
            <Alert type="error" message={formError} onClose={() => setFormError(null)} />
          </div>
        )}
        <form onSubmit={handleSave} className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Tipo *</label>
            <input
              type="text"
              required
              maxLength={50}
              value={form.tipoImovel}
              onChange={(e) => setForm({ ...form, tipoImovel: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">CEP *</label>
            <input
              type="text"
              required
              maxLength={10}
              value={form.cep}
              onChange={(e) => setForm({ ...form, cep: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">Endereço *</label>
            <input
              type="text"
              required
              maxLength={255}
              value={form.endereco}
              onChange={(e) => setForm({ ...form, endereco: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Dormitórios *</label>
            <input
              type="number"
              min={0}
              required
              value={form.dormitorios}
              onChange={(e) => setForm({ ...form, dormitorios: Number(e.target.value) })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Banheiros *</label>
            <input
              type="number"
              min={0}
              required
              value={form.banheiros}
              onChange={(e) => setForm({ ...form, banheiros: Number(e.target.value) })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Suítes *</label>
            <input
              type="number"
              min={0}
              required
              value={form.suites}
              onChange={(e) => setForm({ ...form, suites: Number(e.target.value) })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Metragem (m²) *</label>
            <input
              type="number"
              min={1}
              required
              value={form.metragem}
              onChange={(e) => setForm({ ...form, metragem: Number(e.target.value) })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Valor Aluguel Sugerido (diária/base) *
            </label>
            <input
              type="number"
              min={0}
              step="0.01"
              required
              value={form.valorAluguelSug}
              onChange={(e) => setForm({ ...form, valorAluguelSug: Number(e.target.value) })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">Observações</label>
            <textarea
              rows={2}
              value={form.obs || ''}
              onChange={(e) => setForm({ ...form, obs: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div className="flex justify-end gap-2 sm:col-span-2">
            <button
              type="button"
              onClick={() => setModalOpen(false)}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {saving ? 'Salvando...' : 'Salvar'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
