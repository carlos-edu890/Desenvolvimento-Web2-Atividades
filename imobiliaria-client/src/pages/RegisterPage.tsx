import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Building2 } from 'lucide-react';
import { registerPublicUser } from '../api/authService';
import { extractApiErrorMessage } from '../api/client';
import { validateCliente, validateUsuario } from '../utils/validators';
import { Alert } from '../components/Alert';
import type { ClienteRequest } from '../types';

const EMPTY_CLIENTE: ClienteRequest = {
  nomeCliente: '',
  cpf: '',
  telefone: '',
  email: '',
  dtNascimento: '',
};

export function RegisterPage() {
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [cliente, setCliente] = useState<ClienteRequest>(EMPTY_CLIENTE);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    const payload = {
      login: login.trim(),
      senha,
      cliente: { ...cliente, dtNascimento: cliente.dtNascimento || null },
    };

    const validationError = validateUsuario(payload) ?? validateCliente(cliente);
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    try {
      await registerPublicUser(payload);
      setSuccess('Usuário cadastrado com sucesso! Redirecionando para o login...');
      setTimeout(() => navigate('/login'), 1500);
    } catch (err) {
      setError(extractApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-100 p-4">
      <div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-lg">
        <div className="mb-6 flex flex-col items-center text-center">
          <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-indigo-600 text-white">
            <Building2 className="h-6 w-6" />
          </div>
          <h1 className="text-2xl font-bold text-slate-900">Cadastro de Cliente</h1>
          <p className="mt-1 text-sm text-slate-500">
            Crie seu acesso e informe seus dados cadastrais.
          </p>
        </div>

        {error && (
          <div className="mb-4">
            <Alert type="error" message={error} onClose={() => setError(null)} />
          </div>
        )}
        {success && (
          <div className="mb-4">
            <Alert type="success" message={success} />
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Nome completo</label>
            <input
              type="text"
              required
              maxLength={255}
              value={cliente.nomeCliente}
              onChange={(e) => setCliente({ ...cliente, nomeCliente: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">CPF (11 dígitos)</label>
            <input
              type="text"
              required
              inputMode="numeric"
              maxLength={11}
              value={cliente.cpf}
              onChange={(e) => setCliente({ ...cliente, cpf: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">Telefone</label>
            <input
              type="tel"
              required
              maxLength={12}
              value={cliente.telefone}
              onChange={(e) => setCliente({ ...cliente, telefone: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">E-mail</label>
            <input
              type="email"
              required
              maxLength={100}
              value={cliente.email}
              onChange={(e) => setCliente({ ...cliente, email: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Data de nascimento (opcional)
            </label>
            <input
              type="date"
              value={cliente.dtNascimento}
              onChange={(e) => setCliente({ ...cliente, dtNascimento: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Login (3 a 50 caracteres)
            </label>
            <input
              type="text"
              required
              minLength={3}
              maxLength={50}
              value={login}
              onChange={(e) => setLogin(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-slate-700">
              Senha (mínimo 4 caracteres)
            </label>
            <input
              type="password"
              required
              minLength={4}
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:ring-2 focus:ring-indigo-200 focus:outline-none"
            />
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-indigo-600 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:opacity-50"
          >
            {loading ? 'Cadastrando...' : 'Cadastrar'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Já possui conta?{' '}
          <Link to="/login" className="font-semibold text-indigo-600 hover:underline">
            Voltar ao login
          </Link>
        </p>
      </div>
    </div>
  );
}
