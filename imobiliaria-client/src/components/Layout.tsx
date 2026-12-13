import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  Building2,
  FileText,
  Home,
  LogOut,
  ShieldCheck,
  Users,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { RoleBadge } from './StatusBadge';

export function Layout() {
  const { user, logout, hasRole } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const navItems = [
    { to: '/', label: 'Dashboard', icon: Home, show: true },
    { to: '/imoveis', label: 'Imóveis', icon: Building2, show: true },
    {
      to: '/clientes',
      label: 'Clientes',
      icon: Users,
      show: hasRole('ADMIN', 'ATENDENTE'),
    },
    { to: '/locacoes', label: 'Locações', icon: FileText, show: true },
    {
      to: '/usuarios',
      label: 'Usuários & Perfis',
      icon: ShieldCheck,
      show: hasRole('ADMIN'),
    },
  ];

  return (
    <div className="flex min-h-screen bg-slate-50">
      <aside className="flex w-64 flex-col border-r border-slate-200 bg-white">
        <div className="flex h-16 items-center gap-2.5 border-b border-slate-200 px-6">
          <Building2 className="h-6 w-6 text-indigo-600" />
          <span className="text-lg font-bold tracking-tight text-slate-900">
            Imobiliária
          </span>
        </div>

        <nav className="flex-1 space-y-1 p-4">
          {navItems
            .filter((item) => item.show)
            .map((item) => {
              const Icon = item.icon;
              const active = location.pathname === item.to;
              return (
                <Link
                  key={item.to}
                  to={item.to}
                  className={`flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors ${
                    active
                      ? 'bg-indigo-50 text-indigo-700'
                      : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                  }`}
                >
                  <Icon className="h-4 w-4" />
                  {item.label}
                </Link>
              );
            })}
        </nav>

        <div className="border-t border-slate-200 p-4">
          <div className="mb-3 flex flex-col gap-1">
            <span className="text-sm font-semibold text-slate-900">
              {user?.login}
            </span>
            <div className="flex flex-wrap gap-1">
              {user?.roles.map((r) => (
                <RoleBadge key={r} role={r} />
              ))}
            </div>
          </div>
          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center justify-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            <LogOut className="h-4 w-4" />
            Sair
          </button>
        </div>
      </aside>

      <main className="flex-1 overflow-y-auto p-8">
        <div className="mx-auto max-w-6xl">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
