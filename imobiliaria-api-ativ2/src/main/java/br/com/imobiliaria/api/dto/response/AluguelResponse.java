package br.com.imobiliaria.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AluguelResponse (

    Integer id,
    Integer locacaoId,
    LocalDate dtVencimento,
    BigDecimal valorPago,
    String obs
) {}