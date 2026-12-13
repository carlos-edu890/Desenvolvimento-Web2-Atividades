import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { Layout } from './components/Layout';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { DashboardPage } from './pages/DashboardPage';
import { ImoveisPage } from './pages/ImoveisPage';
import { ClientesPage } from './pages/ClientesPage';
import { LocacoesPage } from './pages/LocacoesPage';
import { UsuariosPage } from './pages/UsuariosPage';

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route
            path="/"
            element={
              <ProtectedRoute>
                <Layout />
              </ProtectedRoute>
            }
          >
            <Route index element={<DashboardPage />} />
            <Route path="imoveis" element={<ImoveisPage />} />
            <Route
              path="clientes"
              element={
                <ProtectedRoute allowedRoles={['ADMIN', 'ATENDENTE']}>
                  <ClientesPage />
                </ProtectedRoute>
              }
            />
            <Route path="locacoes" element={<LocacoesPage />} />
            <Route
              path="usuarios"
              element={
                <ProtectedRoute allowedRoles={['ADMIN']}>
                  <UsuariosPage />
                </ProtectedRoute>
              }
            />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
