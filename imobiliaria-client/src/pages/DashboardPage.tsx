import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Building2, FileText, ShieldCheck, Users, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { imovelService } from '../api/imovelService';
import { clienteService } from '../api/clienteService';
import { locacaoService } from '../api/locacaoService';
import { usuarioService } from '../api/usuarioService';
import { extractApiErrorMessage } from '../api/client';
import { Alert } from '../components/Alert';

export function DashboardPage() {
  const { user, hasRole } = useAuth();
  const [stats, setStats] = useState({
    imoveis: 0,
    clientes: 0,
    locacoesAtivas: 0,
    usuarios: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    async function loadStats() {
      setLoading(true);
      setError(null);
      try {
        const [imoveis, locacoes] = await Promise.all([
          imovelService.listar(),
          locacaoService.listar(),
        ]);

        let clientesCount = 0;
        if (hasRole('ADMIN', 'ATENDENTE')) {
          const clientes = await clienteService.listar();
          clientesCount = clientes.length;
        }

        let usuariosCount = 0;
        if (hasRole('ADMIN')) {
          const usuarios = await usuarioService.listar();
          usuariosCount = usuarios.length;
        }

        if (active) {
          setStats({
            imoveis: imoveis.length,
            clientes: clientesCount,
            locacoesAtivas: locacoes.filter(
              (l) => String(l.ativo).toUpperCase() === 'ATIVO'
            ).length,
            usuarios: usuariosCount,
          });
        }
      } catch (err) {
        if (active) setError(extractApiErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadStats();
    return () => {
      active = false;
    };
  }, [hasRole]);

  const cards = [
    {
      title: 'Imóveis Cadastrados',
      value: stats.imoveis,
      to: '/imoveis',
      icon: Building2,
      color: 'bg-indigo-50 text-indigo-600',
      show: true,
    },
    {
      title: 'Clientes',
      value: stats.clientes,
      to: '/clientes',
      icon: Users,
      color: 'bg-emerald-50 text-emerald-600',
      show: hasRole('ADMIN', 'ATENDENTE'),
    },
    {
      title: 'Locações Ativas',
      value: stats.locacoesAtivas,
      to: '/locacoes',
      icon: FileText,
      color: 'bg-amber-50 text-amber-600',
      show: true,
    },
    {
      title: 'Usuários do Sistema',
      value: stats.usuarios,
      to: '/usuarios',
      icon: ShieldCheck,
      color: 'bg-purple-50 text-purple-600',
      show: hasRole('ADMIN'),
    },
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">
          Olá, {user?.login}
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Painel de controle do Sistema de Imobiliária
        </p>
      </div>

      {error && <Alert type="error" message={error} onClose={() => setError(null)} />}

      <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
        {cards
          .filter((c) => c.show)
          .map((card) => {
            const Icon = card.icon;
            return (
              <Link
                key={card.to}
                to={card.to}
                className="group rounded-xl border border-slate-200 bg-white p-5 shadow-xs transition hover:border-indigo-300 hover:shadow-md"
              >
                <div className="flex items-center justify-between">
                  <div className={`rounded-lg p-2.5 ${card.color}`}>
                    <Icon className="h-5 w-5" />
                  </div>
                  <ArrowRight className="h-4 w-4 text-slate-400 transition group-hover:translate-x-0.5 group-hover:text-indigo-600" />
                </div>
                <div className="mt-4">
                  <p className="text-sm font-medium text-slate-500">{card.title}</p>
                  <p className="mt-1 text-3xl font-bold text-slate-900">
                    {loading ? '...' : card.value}
                  </p>
                </div>
              </Link>
            );
          })}
      </div>
    </div>
  );
}
