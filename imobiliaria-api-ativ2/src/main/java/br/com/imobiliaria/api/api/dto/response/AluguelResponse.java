package br.com.imobiliaria.api.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AluguelResponse {

    private Integer id;
    private Integer locacaoId;
    private LocalDate dtVencimento;
    private BigDecimal valorPago;
    private String obs;
}
