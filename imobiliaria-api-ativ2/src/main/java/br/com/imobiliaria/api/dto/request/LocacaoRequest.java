package br.com.imobiliaria.api.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.imobiliaria.domain.model.StatusLocacao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LocacaoRequest(

    @NotNull
    @Valid
    ImovelRequest imovel,

    @NotNull
    @Valid
    ClienteRequest inquilino,

    @NotNull
    StatusLocacao ativo,

    @FutureOrPresent
    LocalDate dataFim,

    @NotNull
    LocalDate dataInicio,

    @NotNull
    @Min(1)
    @Max(31)
    Integer diaVencimento,

    @NotNull
    @DecimalMin("0.0")
    BigDecimal percMulta,

    @NotNull
    @DecimalMin("0.0")
    BigDecimal valorAluguel,

    String obs
) {
    @AssertTrue(message = "A data de fim deve ser igual ou posterior à data de início.")
    public boolean isPeriodoValido() {
        return dataFim == null || dataInicio == null || !dataFim.isBefore(dataInicio);
    }
}
