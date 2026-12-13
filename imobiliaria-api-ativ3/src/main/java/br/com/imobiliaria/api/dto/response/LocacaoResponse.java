package br.com.imobiliaria.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.imobiliaria.domain.model.StatusLocacao;

public record LocacaoResponse(

    Integer id,
    ImovelResponse imovel,
    ClienteResponse inquilino,
    StatusLocacao ativo,
    LocalDate dataFim,
    LocalDate dataInicio,
    Integer diaVencimento,
    BigDecimal percMulta,
    BigDecimal valorAluguel,
    String obs
) {}
