-- Criar tabela de Clientes
CREATE TABLE IF NOT EXISTS clientes (
    id INT(11) NOT NULL AUTO_INCREMENT,
    nome_cliente VARCHAR(255),
    cpf VARCHAR(11),
    telefone VARCHAR(12),
    email VARCHAR(100),
    dt_nascimento DATE,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Criar tabela de Imóveis
CREATE TABLE IF NOT EXISTS imoveis (
    id INT(11) NOT NULL AUTO_INCREMENT,
    tipo_imovel VARCHAR(50),
    endereco VARCHAR(255),
    cep VARCHAR(10),
    dormitorios INT,
    banheiros INT,
    suites INT,
    metragem INT,
    valor_aluguel_sug DECIMAL(10, 2),
    obs TEXT,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Criar tabela de Locação
CREATE TABLE IF NOT EXISTS locacao (
    id INT(11) NOT NULL AUTO_INCREMENT,
    id_imovel INT(11),
    id_inquilino INT(11),
    ativo TINYINT(1),
    data_fim DATE,
    data_inicio DATE,
    dia_vencimento INT,
    perc_multa DECIMAL(5, 2),
    valor_aluguel DECIMAL(10, 2),
    obs TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_locacao_imovel FOREIGN KEY (id_imovel) REFERENCES imoveis(id),
    CONSTRAINT fk_locacao_inquilino FOREIGN KEY (id_inquilino) REFERENCES clientes(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Criar tabela de Aluguéis
CREATE TABLE IF NOT EXISTS alugueis (
    id INT(11) NOT NULL AUTO_INCREMENT,
    id_locacao INT(11),
    dt_vencimento DATE,
    valor_pago DECIMAL(10, 2),
    obs TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_alugueis_locacao FOREIGN KEY (id_locacao) REFERENCES locacao(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;