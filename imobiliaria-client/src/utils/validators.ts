import type {
  ClienteRequest,
  ImovelRequest,
  LocacaoRequest,
  UsuarioCadastroPublicoRequest,
} from '../types';

export function validateCliente(data: ClienteRequest): string | null {
  if (!data.nomeCliente.trim()) return 'Nome do cliente é obrigatório.';
  if (data.nomeCliente.length > 255) return 'Nome do cliente deve ter no máximo 255 caracteres.';
  if (!/^\d{11}$/.test(data.cpf)) return 'CPF deve conter exatamente 11 dígitos numéricos.';
  if (!data.telefone.trim()) return 'Telefone é obrigatório.';
  if (data.telefone.length > 12) return 'Telefone deve ter no máximo 12 caracteres.';
  if (!data.email.trim()) return 'E-mail é obrigatório.';
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) return 'E-mail inválido.';
  if (data.email.length > 100) return 'E-mail deve ter no máximo 100 caracteres.';
  if (data.dtNascimento) {
    const today = new Date().toISOString().split('T')[0];
    if (data.dtNascimento >= today) {
      return 'Data de nascimento deve ser uma data no passado.';
    }
  }
  return null;
}

export function validateImovel(data: ImovelRequest): string | null {
  if (!data.tipoImovel.trim()) return 'Tipo do imóvel é obrigatório.';
  if (data.tipoImovel.length > 50) return 'Tipo do imóvel deve ter no máximo 50 caracteres.';
  if (!data.endereco.trim()) return 'Endereço é obrigatório.';
  if (data.endereco.length > 255) return 'Endereço deve ter no máximo 255 caracteres.';
  if (!data.cep.trim()) return 'CEP é obrigatório.';
  if (data.cep.length > 10) return 'CEP deve ter no máximo 10 caracteres.';
  if (data.dormitorios < 0) return 'Dormitórios deve ser maior ou igual a 0.';
  if (data.banheiros < 0) return 'Banheiros deve ser maior ou igual a 0.';
  if (data.suites < 0) return 'Suítes deve ser maior ou igual a 0.';
  if (data.metragem < 1) return 'Metragem deve ser de pelo menos 1 m².';
  if (data.valorAluguelSug < 0) return 'Valor do aluguel sugerido deve ser maior ou igual a 0.';
  return null;
}

export function validateLocacao(data: Partial<LocacaoRequest>): string | null {
  if (!data.imovel) return 'Selecione um imóvel.';
  if (!data.inquilino) return 'Selecione um inquilino.';
  if (!data.dataInicio) return 'Data de início é obrigatória.';
  if (!data.dataFim) return 'Data de término é obrigatória.';
  const today = new Date().toISOString().split('T')[0];
  if (data.dataFim < today) {
    return 'Data de término deve ser hoje ou uma data futura.';
  }
  if (data.dataFim <= data.dataInicio) {
    return 'A data de término deve ser posterior à data de início.';
  }
  if (data.diaVencimento == null || data.diaVencimento < 1 || data.diaVencimento > 31) {
    return 'Dia de vencimento deve estar entre 1 e 31.';
  }
  if (data.percMulta == null || data.percMulta < 0) {
    return 'Percentual de multa deve ser maior ou igual a 0.';
  }
  return null;
}

export function validateUsuario(data: Pick<UsuarioCadastroPublicoRequest, 'login' | 'senha'>): string | null {
  if (!data.login.trim() || data.login.trim().length < 3 || data.login.trim().length > 50) {
    return 'Login deve ter entre 3 e 50 caracteres.';
  }
  if (!data.senha || data.senha.length < 4) {
    return 'Senha deve ter no mínimo 4 caracteres.';
  }
  return null;
}
