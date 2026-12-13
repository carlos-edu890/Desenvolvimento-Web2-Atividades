import type { StatusLocacao } from '../types';

export function StatusBadge({ status }: { status: StatusLocacao | string }) {
  const isAtivo = String(status).toUpperCase() === 'ATIVO';
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
        isAtivo
          ? 'bg-emerald-100 text-emerald-800'
          : 'bg-slate-100 text-slate-700'
      }`}
    >
      {isAtivo ? 'ATIVO' : 'INATIVO'}
    </span>
  );
}

export function RoleBadge({ role }: { role: string }) {
  const styles: Record<string, string> = {
    ADMIN: 'bg-purple-100 text-purple-800',
    ATENDENTE: 'bg-blue-100 text-blue-800',
    CLIENTE: 'bg-amber-100 text-amber-800',
  };
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
        styles[role] || 'bg-slate-100 text-slate-700'
      }`}
    >
      {role}
    </span>
  );
}
