import React, { useEffect, useState } from 'react';
import { Plus, Shield, Trash2 } from 'lucide-react';
import { usuarioService } from '../api/usuarioService';
import { extractApiErrorMessage } from '../api/client';
import { validateUsuario } from '../utils/validators';
import type { PerfilResponse, UsuarioResponse } from '../types';
import { Alert } from '../components/Alert';
import { Modal } from '../components/Modal';
import { RoleBadge } from '../components/StatusBadge';

export function UsuariosPage() {
  const [usuarios, setUsuarios] = useState<UsuarioResponse[]>([]);
  const [perfisDisponiveis, setPerfisDisponiveis] = useState<PerfilResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [createOpen, setCreateOpen] = useState(false);
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [selectedPerfis, setSelectedPerfis] = useState<string[]>(['CLIENTE']);
  const [clienteId, setClienteId] = useState('');
  const [formError, setFormError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const [editPerfisUser, setEditPerfisUser] = useState<UsuarioResponse | null>(null);
  const [editPerfisList, setEditPerfisList] = useState<string[]>([]);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [users, perfis] = await Promise.all([
        usuarioService.listar(),
        usuarioService.listarPerfis(),
      ]);
      setUsuarios(users);
      setPerfisDisponiveis(perfis);
    } catch (err) {
      setError(extractApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const togglePerfil = (list: string[], setList: (v: string[]) => void, nome: string) => {
    if (list.includes(nome)) {
      setList(list.filter((p) => p !== nome));
    } else {
      setList([...list, nome]);
    }
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    const err = validateUsuario({ login, senha });
    if (err) {
      setFormError(err);
      return;
    }
    setSaving(true);
    try {
      await usuarioService.criar({
        login: login.trim(),
        senha,
        perfis: selectedPerfis,
        clienteId: clienteId ? Number(clienteId) : null,
      });
      setSuccess('Usuário criado com sucesso!');
      setCreateOpen(false);
      setLogin('');
      setSenha('');
      await loadData();
    } catch (e) {
      setFormError(extractApiErrorMessage(e));
    } finally {
      setSaving(false);
    }
  };

  const handleUpdatePerfis = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editPerfisUser) return;
    if (editPerfisList.length === 0) {
      setFormError('Selecione pelo menos um perfil.');
      return;
    }
    setSaving(true);
    try {
      await usuarioService.atualizarPerfis(editPerfisUser.id, {
        perfis: editPerfisList,
      });
      setSuccess('Perfis atualizados com sucesso!');
      setEditPerfisUser(null);
      await loadData();
    } catch (e) {
      setFormError(extractApiErrorMessage(e));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Deseja realmente excluir este usuário?')) return;
    setError(null);
    setSuccess(null);
    try {
      await usuarioService.excluir(id);
      setSuccess('Usuário excluído com sucesso!');
      await loadData();
    } catch (e) {
      setError(extractApiErrorMessage(e));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Usuários & Perfis</h1>
          <p className="text-sm text-slate-500">
            Administração de contas e permissões (ROLE_ADMIN)
          </p>
        </div>
        <button
          type="button"
          onClick={() => {
            setFormError(null);
            setCreateOpen(true);
          }}
          className="flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700"
        >
          <Plus className="h-4 w-4" />
          Novo Usuário
        </button>
      </div>

      {error && <Alert type="error" message={error} onClose={() => setError(null)} />}
      {success && <Alert type="success" message={success} onClose={() => setSuccess(null)} />}

      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <table className="w-full text-left text-sm">
          <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th className="px-4 py-3">ID</th>
              <th className="px-4 py-3">Login</th>
              <th className="px-4 py-3">Perfis</th>
              <th className="px-4 py-3">Cliente ID</th>
              <th className="px-4 py-3 text-right">Ações</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {loading ? (
              <tr>
                <td colSpan={5} className="px-4 py-8 text-center text-slate-500">
                  Carregando usuários...
                </td>
              </tr>
            ) : (
              usuarios.map((u) => (
                <tr key={u.id} className="hover:bg-slate-50">
                  <td className="px-4 py-3 font-medium text-slate-900">#{u.id}</td>
                  <td className="px-4 py-3 font-medium">{u.login}</td>
                  <td className="px-4 py-3">
                    <div className="flex flex-wrap gap-1">
                      {u.perfis.map((p) => (
                        <RoleBadge key={p} role={p} />
                      ))}
                    </div>
                  </td>
                  <td className="px-4 py-3">{u.clienteId ?? '-'}</td>
                  <td className="px-4 py-3 text-right">
                    <div className="inline-flex gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          setFormError(null);
                          setEditPerfisUser(u);
                          setEditPerfisList(u.perfis);
                        }}
                        className="rounded p-1 text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                        title="Alterar Perfis"
                      >
                        <Shield className="h-4 w-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => handleDelete(u.id)}
                        className="rounded p-1 text-slate-500 hover:bg-red-50 hover:text-red-600"
                        title="Excluir"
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

      <Modal open={createOpen} title="Novo Usuário" onClose={() => setCreateOpen(false)}>
        {formError && (
          <div className="mb-4">
            <Alert type="error" message={formError} onClose={() => setFormError(null)} />
          </div>
        )}
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Login *</label>
            <input
              type="text"
              required
              minLength={3}
              maxLength={50}
              value={login}
              onChange={(e) => setLogin(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Senha *</label>
            <input
              type="password"
              required
              minLength={4}
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Perfis</label>
            <div className="flex flex-wrap gap-3">
              {perfisDisponiveis.map((p) => (
                <label key={p.id} className="flex items-center gap-2 text-sm">
                  <input
                    type="checkbox"
                    checked={selectedPerfis.includes(p.nome)}
                    onChange={() => togglePerfil(selectedPerfis, setSelectedPerfis, p.nome)}
                  />
                  {p.nome}
                </label>
              ))}
            </div>
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Cliente ID (opcional)
            </label>
            <input
              type="number"
              min={1}
              value={clienteId}
              onChange={(e) => setClienteId(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setCreateOpen(false)}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white"
            >
              {saving ? 'Salvando...' : 'Criar'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(editPerfisUser)}
        title={`Perfis de ${editPerfisUser?.login || ''}`}
        onClose={() => setEditPerfisUser(null)}
      >
        {formError && (
          <div className="mb-4">
            <Alert type="error" message={formError} onClose={() => setFormError(null)} />
          </div>
        )}
        <form onSubmit={handleUpdatePerfis} className="space-y-4">
          <div className="flex flex-wrap gap-4">
            {perfisDisponiveis.map((p) => (
              <label key={p.id} className="flex items-center gap-2 text-sm">
                <input
                  type="checkbox"
                  checked={editPerfisList.includes(p.nome)}
                  onChange={() => togglePerfil(editPerfisList, setEditPerfisList, p.nome)}
                />
                {p.nome}
              </label>
            ))}
          </div>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setEditPerfisUser(null)}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white"
            >
              {saving ? 'Salvando...' : 'Atualizar'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
