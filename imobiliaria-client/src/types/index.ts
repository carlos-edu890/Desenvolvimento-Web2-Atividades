export type Role = 'ADMIN' | 'ATENDENTE' | 'CLIENTE';

export type StatusLocacao = 'ATIVO' | 'INATIVO';

export interface PerfilResponse {
  id: number;
  nome: string;
}

export interface UsuarioResponse {
  id: number;
  login: string;
  perfis: string[];
  clienteId?: number | null;
}

export interface UsuarioCadastroPublicoRequest {
  login: string;
  senha: string;
  cliente: Omit<ClienteRequest, 'dtNascimento'> & { dtNascimento: string | null };
}

export interface UsuarioAdminRequest {
  login: string;
  senha: string;
  perfis?: string[];
  clienteId?: number | null;
}

export interface AtualizarPerfisRequest {
  perfis: string[];
}

export interface ClienteRequest {
  nomeCliente: string;
  cpf: string;
  telefone: string;
  email: string;
  dtNascimento: string; // YYYY-MM-DD
}

export interface ClienteResponse {
  id: number;
  nomeCliente: string;
  cpf: string;
  telefone: string;
  email: string;
  dtNascimento: string;
}

export interface ImovelRequest {
  tipoImovel: string;
  endereco: string;
  cep: string;
  dormitorios: number;
  banheiros: number;
  suites: number;
  metragem: number;
  valorAluguelSug: number;
  obs?: string;
}

export interface ImovelResponse {
  id: number;
  tipoImovel: string;
  endereco: string;
  cep: string;
  dormitorios: number;
  banheiros: number;
  suites: number;
  metragem: number;
  valorAluguelSug: number;
  obs?: string;
}

export interface ImovelFiltroRequest {
  tipoImovel?: string;
  endereco?: string;
  cep?: string;
  dormitorios?: number;
  banheiros?: number;
  suites?: number;
  metragem?: number;
  valorAluguelSug?: number;
  obs?: string;
}

export interface LocacaoRequest {
  imovel: ImovelRequest;
  inquilino: ClienteRequest;
  ativo: StatusLocacao;
  dataInicio: string; // YYYY-MM-DD
  dataFim: string; // YYYY-MM-DD
  diaVencimento: number;
  percMulta: number;
  obs?: string;
}

export interface LocacaoResponse {
  id: number;
  imovel: ImovelResponse;
  inquilino: ClienteResponse;
  ativo: StatusLocacao;
  dataInicio: string;
  dataFim: string;
  diaVencimento: number;
  percMulta: number;
  valorAluguel?: number;
  obs?: string;
}

export interface ApiErrorField {
  campo?: string;
  mensagem?: string;
}

export interface ApiErrorResponse {
  status?: number;
  titulo?: string;
  mensagem?: string;
  detail?: string;
  message?: string;
  erros?: ApiErrorField[];
}
