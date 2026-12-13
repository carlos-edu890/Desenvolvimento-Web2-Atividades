import React, { useEffect, useState } from 'react';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import { clienteService } from '../api/clienteService';
import { extractApiErrorMessage } from '../api/client';
import { validateCliente } from '../utils/validators';
import type { ClienteRequest, ClienteResponse } from '../types';
import { Alert } from '../components/Alert';
import { Modal } from '../components/Modal';

const EMPTY_CLIENTE: ClienteRequest = {
  nomeCliente: '',
  cpf: '',
  telefone: '',
  email: '',
  dtNascimento: '',
};

export function ClientesPage() {
  const [clientes, setClientes] = useState<ClienteResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<ClienteRequest>(EMPTY_CLIENTE);
  const [formError, setFormError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const loadClientes = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await clienteService.listar();
      setClientes(data);
    } catch (err) {
      setError(extractApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadClientes();
  }, []);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_CLIENTE);
    setFormError(null);
    setModalOpen(true);
  };

  const openEdit = (cliente: ClienteResponse) => {
    setEditingId(cliente.id);
    setForm({
      nomeCliente: cliente.nomeCliente,
      cpf: cliente.cpf,
      telefone: cliente.telefone,
      email: cliente.email,
      dtNascimento: cliente.dtNascimento || '',
    });
    setFormError(null);
    setModalOpen(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    const validationErr = validateCliente(form);
    if (validationErr) {
      setFormError(validationErr);
      return;
    }

    setSaving(true);
    try {
      if (editingId) {
        await clienteService.atualizar(editingId, form);
        setSuccess('Cliente atualizado com sucesso!');
      } else {
        await clienteService.criar(form);
        setSuccess('Cliente cadastrado com sucesso!');
      }
      setModalOpen(false);
      await loadClientes();
    } catch (err) {
      setFormError(extractApiErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Deseja realmente excluir este cliente?')) return;
    setError(null);
    setSuccess(null);
    try {
      await clienteService.excluir(id);
      setSuccess('Cliente excluído com sucesso!');
      await loadClientes();
    } catch (err) {
      setError(extractApiErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Clientes</h1>
          <p className="text-sm text-slate-500">
            Gerenciamento de inquilinos e clientes cadastrados
          </p>
        </div>
        <button
          type="button"
          onClick={openCreate}
          className="flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700"
        >
          <Plus className="h-4 w-4" />
          Novo Cliente
        </button>
      </div>

      {error && <Alert type="error" message={error} onClose={() => setError(null)} />}
      {success && <Alert type="success" message={success} onClose={() => setSuccess(null)} />}

      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">ID</th>
                <th className="px-4 py-3">Nome</th>
                <th className="px-4 py-3">CPF</th>
                <th className="px-4 py-3">Telefone</th>
                <th className="px-4 py-3">E-mail</th>
                <th className="px-4 py-3">Nascimento</th>
                <th className="px-4 py-3 text-right">Ações</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {loading ? (
                <tr>
                  <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                    Carregando clientes...
                  </td>
                </tr>
              ) : clientes.length === 0 ? (
                <tr>
                  <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                    Nenhum cliente cadastrado.
                  </td>
                </tr>
              ) : (
                clientes.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-900">#{c.id}</td>
                    <td className="px-4 py-3">{c.nomeCliente}</td>
                    <td className="px-4 py-3 font-mono text-xs">{c.cpf}</td>
                    <td className="px-4 py-3">{c.telefone}</td>
                    <td className="px-4 py-3">{c.email}</td>
                    <td className="px-4 py-3">{c.dtNascimento || '-'}</td>
                    <td className="px-4 py-3 text-right">
                      <div className="inline-flex gap-2">
                        <button
                          type="button"
                          onClick={() => openEdit(c)}
                          className="rounded p-1 text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                        >
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => handleDelete(c.id)}
                          className="rounded p-1 text-slate-500 hover:bg-red-50 hover:text-red-600"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      <Modal
        open={modalOpen}
        title={editingId ? 'Editar Cliente' : 'Novo Cliente'}
        onClose={() => setModalOpen(false)}
      >
        {formError && (
          <div className="mb-4">
            <Alert type="error" message={formError} onClose={() => setFormError(null)} />
          </div>
        )}
        <form onSubmit={handleSave} className="grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label className="mb-1 block text-sm font-medium text-slate-700">Nome Completo *</label>
            <input
              type="text"
              required
              maxLength={255}
              value={form.nomeCliente}
              onChange={(e) => setForm({ ...form, nomeCliente: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              CPF (11 dígitos) *
            </label>
            <input
              type="text"
              required
              maxLength={11}
              pattern="\d{11}"
              placeholder="12345678901"
              value={form.cpf}
              onChange={(e) => setForm({ ...form, cpf: e.target.value.replace(/\D/g, '') })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Telefone (máx 12) *
            </label>
            <input
              type="text"
              required
              maxLength={12}
              value={form.telefone}
              onChange={(e) => setForm({ ...form, telefone: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">E-mail *</label>
            <input
              type="email"
              required
              maxLength={100}
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Data de Nascimento
            </label>
            <input
              type="date"
              value={form.dtNascimento}
              onChange={(e) => setForm({ ...form, dtNascimento: e.target.value })}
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
