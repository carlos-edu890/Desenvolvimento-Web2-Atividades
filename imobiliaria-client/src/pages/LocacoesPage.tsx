import React, { useEffect, useMemo, useState } from 'react';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import { locacaoService } from '../api/locacaoService';
import { imovelService } from '../api/imovelService';
import { clienteService } from '../api/clienteService';
import { extractApiErrorMessage } from '../api/client';
import { validateLocacao } from '../utils/validators';
import { useAuth } from '../context/AuthContext';
import type {
  ClienteResponse,
  ImovelResponse,
  LocacaoRequest,
  LocacaoResponse,
  StatusLocacao,
} from '../types';
import { Alert } from '../components/Alert';
import { Modal } from '../components/Modal';
import { StatusBadge } from '../components/StatusBadge';

export function LocacoesPage() {
  const { hasRole } = useAuth();
  const isStaff = hasRole('ADMIN', 'ATENDENTE');

  const [locacoes, setLocacoes] = useState<LocacaoResponse[]>([]);
  const [imoveis, setImoveis] = useState<ImovelResponse[]>([]);
  const [clientes, setClientes] = useState<ClienteResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [selectedImovelId, setSelectedImovelId] = useState<number | ''>('');
  const [selectedClienteId, setSelectedClienteId] = useState<number | ''>('');
  const [ativo, setAtivo] = useState<StatusLocacao>('ATIVO');
  const [dataInicio, setDataInicio] = useState('');
  const [dataFim, setDataFim] = useState('');
  const [diaVencimento, setDiaVencimento] = useState(10);
  const [percMulta, setPercMulta] = useState(2.0);
  const [obs, setObs] = useState('');
  const [formError, setFormError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [locs, imvs] = await Promise.all([
        locacaoService.listar(),
        imovelService.listar(),
      ]);
      setLocacoes(locs);
      setImoveis(imvs);
      if (isStaff) {
        const clis = await clienteService.listar();
        setClientes(clis);
      }
    } catch (err) {
      setError(extractApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [isStaff]);

  const estimatedTotal = useMemo(() => {
    const imv = imoveis.find((i) => i.id === selectedImovelId);
    if (!imv || !dataInicio || !dataFim || dataFim <= dataInicio) return null;
    const diffMs = new Date(dataFim).getTime() - new Date(dataInicio).getTime();
    const days = Math.round(diffMs / (1000 * 60 * 60 * 24));
    return days * imv.valorAluguelSug;
  }, [imoveis, selectedImovelId, dataInicio, dataFim]);

  const openCreate = () => {
    setEditingId(null);
    setSelectedImovelId(imoveis[0]?.id || '');
    setSelectedClienteId(clientes[0]?.id || '');
    setAtivo('ATIVO');
    setDataInicio('');
    setDataFim('');
    setDiaVencimento(10);
    setPercMulta(2.0);
    setObs('');
    setFormError(null);
    setModalOpen(true);
  };

  const openEdit = (loc: LocacaoResponse) => {
    setEditingId(loc.id);
    setSelectedImovelId(loc.imovel.id);
    setSelectedClienteId(loc.inquilino.id);
    setAtivo(
      String(loc.ativo).toUpperCase() === 'ATIVO' ? 'ATIVO' : 'INATIVO'
    );
    setDataInicio(loc.dataInicio);
    setDataFim(loc.dataFim);
    setDiaVencimento(loc.diaVencimento);
    setPercMulta(loc.percMulta);
    setObs(loc.obs || '');
    setFormError(null);
    setModalOpen(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);

    const imovel = imoveis.find((i) => i.id === selectedImovelId);
    const inquilino = clientes.find((c) => c.id === selectedClienteId);

    const payload: Partial<LocacaoRequest> = {
      imovel,
      inquilino,
      ativo,
      dataInicio,
      dataFim,
      diaVencimento,
      percMulta,
      obs,
    };

    const validationErr = validateLocacao(payload);
    if (validationErr) {
      setFormError(validationErr);
      return;
    }

    setSaving(true);
    try {
      if (editingId) {
        await locacaoService.atualizar(editingId, payload as LocacaoRequest);
        setSuccess('Locação atualizada com sucesso!');
      } else {
        await locacaoService.criar(payload as LocacaoRequest);
        setSuccess('Locação criada com sucesso!');
      }
      setModalOpen(false);
      await loadData();
    } catch (err) {
      setFormError(extractApiErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Deseja realmente excluir esta locação?')) return;
    setError(null);
    setSuccess(null);
    try {
      await locacaoService.excluir(id);
      setSuccess('Locação excluída com sucesso!');
      await loadData();
    } catch (err) {
      setError(extractApiErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Locações</h1>
          <p className="text-sm text-slate-500">
            Contratos de locação com validação de período e conflitos
          </p>
        </div>
        {isStaff && (
          <button
            type="button"
            onClick={openCreate}
            className="flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700"
          >
            <Plus className="h-4 w-4" />
            Nova Locação
          </button>
        )}
      </div>

      {error && <Alert type="error" message={error} onClose={() => setError(null)} />}
      {success && <Alert type="success" message={success} onClose={() => setSuccess(null)} />}

      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">ID</th>
                <th className="px-4 py-3">Imóvel</th>
                <th className="px-4 py-3">Inquilino</th>
                <th className="px-4 py-3">Período</th>
                <th className="px-4 py-3">Valor Total</th>
                <th className="px-4 py-3">Status</th>
                {isStaff && <th className="px-4 py-3 text-right">Ações</th>}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {loading ? (
                <tr>
                  <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                    Carregando locações...
                  </td>
                </tr>
              ) : locacoes.length === 0 ? (
                <tr>
                  <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                    Nenhuma locação encontrada.
                  </td>
                </tr>
              ) : (
                locacoes.map((loc) => (
                  <tr key={loc.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-900">#{loc.id}</td>
                    <td className="px-4 py-3">{loc.imovel?.endereco}</td>
                    <td className="px-4 py-3">{loc.inquilino?.nomeCliente}</td>
                    <td className="px-4 py-3 text-xs text-slate-600">
                      {loc.dataInicio} até {loc.dataFim}
                    </td>
                    <td className="px-4 py-3 font-medium text-emerald-700">
                      {loc.valorAluguel != null
                        ? `R$ ${Number(loc.valorAluguel).toFixed(2)}`
                        : '-'}
                    </td>
                    <td className="px-4 py-3">
                      <StatusBadge status={loc.ativo} />
                    </td>
                    {isStaff && (
                      <td className="px-4 py-3 text-right">
                        <div className="inline-flex gap-2">
                          <button
                            type="button"
                            onClick={() => openEdit(loc)}
                            className="rounded p-1 text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                          >
                            <Pencil className="h-4 w-4" />
                          </button>
                          <button
                            type="button"
                            onClick={() => handleDelete(loc.id)}
                            className="rounded p-1 text-slate-500 hover:bg-red-50 hover:text-red-600"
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
      </div>

      <Modal
        open={modalOpen}
        title={editingId ? 'Editar Locação' : 'Nova Locação'}
        onClose={() => setModalOpen(false)}
      >
        {formError && (
          <div className="mb-4">
            <Alert type="error" message={formError} onClose={() => setFormError(null)} />
          </div>
        )}
        <form onSubmit={handleSave} className="grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">Imóvel *</label>
            <select
              required
              value={selectedImovelId}
              onChange={(e) => setSelectedImovelId(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">Selecione um imóvel...</option>
              {imoveis.map((i) => (
                <option key={i.id} value={i.id}>
                  #{i.id} - {i.tipoImovel} ({i.endereco}) - R$ {i.valorAluguelSug}/dia
                </option>
              ))}
            </select>
          </div>
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">Inquilino *</label>
            <select
              required
              value={selectedClienteId}
              onChange={(e) => setSelectedClienteId(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">Selecione um cliente...</option>
              {clientes.map((c) => (
                <option key={c.id} value={c.id}>
                  #{c.id} - {c.nomeCliente} (CPF: {c.cpf})
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Data Início *</label>
            <input
              type="date"
              required
              value={dataInicio}
              onChange={(e) => setDataInicio(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Data Fim *</label>
            <input
              type="date"
              required
              value={dataFim}
              onChange={(e) => setDataFim(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Dia Vencimento (1-31) *
            </label>
            <input
              type="number"
              min={1}
              max={31}
              required
              value={diaVencimento}
              onChange={(e) => setDiaVencimento(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Percentual Multa (%) *
            </label>
            <input
              type="number"
              min={0}
              step="0.01"
              required
              value={percMulta}
              onChange={(e) => setPercMulta(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Status *</label>
            <select
              value={ativo}
              onChange={(e) => setAtivo(e.target.value as StatusLocacao)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="ATIVO">ATIVO</option>
              <option value="INATIVO">INATIVO</option>
            </select>
          </div>
          <div className="flex items-end">
            {estimatedTotal !== null && (
              <div className="w-full rounded-lg bg-emerald-50 px-3 py-2 text-sm font-semibold text-emerald-800">
                Total estimado: R$ {estimatedTotal.toFixed(2)}
              </div>
            )}
          </div>
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">Observações</label>
            <textarea
              rows={2}
              value={obs}
              onChange={(e) => setObs(e.target.value)}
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
