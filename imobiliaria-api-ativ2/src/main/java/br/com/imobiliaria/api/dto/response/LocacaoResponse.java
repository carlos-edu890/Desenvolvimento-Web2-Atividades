package br.com.imobiliaria.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LocacaoResponse(

    Integer id,
    ImovelResponse imovel,
    ClienteResponse inquilino,
    Boolean ativo,
    LocalDate dataFim,
    LocalDate dataInicio,
    Integer diaVencimento,
    BigDecimal percMulta,
    BigDecimal valorAluguel,
    String obs
) {}
