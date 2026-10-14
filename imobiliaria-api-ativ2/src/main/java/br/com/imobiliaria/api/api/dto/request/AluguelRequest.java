package br.com.imobiliaria.api.api.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AluguelRequest {

    @NotNull
    private Integer locacaoId;

    @NotNull
    private LocalDate dtVencimento;

    @DecimalMin("0.0")
    private BigDecimal valorPago;

    private String obs;
}
