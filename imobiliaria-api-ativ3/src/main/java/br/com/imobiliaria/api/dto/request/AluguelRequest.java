package br.com.imobiliaria.api.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record AluguelRequest(

    @NotNull
    Integer locacaoId,

    @NotNull
    LocalDate dtVencimento,

    @DecimalMin("0.0")
    BigDecimal valorPago,

    String obs
) {}