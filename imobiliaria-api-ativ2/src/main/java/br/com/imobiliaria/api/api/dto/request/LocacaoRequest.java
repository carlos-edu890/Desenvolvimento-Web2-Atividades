package br.com.imobiliaria.api.api.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LocacaoRequest {

    @NotNull
    @Valid
    private ImovelRequest imovel;

    @NotNull
    @Valid
    private ClienteRequest inquilino;

    @NotNull
    private Boolean ativo;

    @FutureOrPresent
    private LocalDate dataFim;

    @NotNull
    private LocalDate dataInicio;

    @NotNull
    @Min(1)
    @Max(31)
    private Integer diaVencimento;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal percMulta;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal valorAluguel;

    private String obs;

    @AssertTrue(message = "A data de fim deve ser igual ou posterior à data de início.")
    public boolean isPeriodoValido() {
        return dataFim == null || dataInicio == null || !dataFim.isBefore(dataInicio);
    }
}
