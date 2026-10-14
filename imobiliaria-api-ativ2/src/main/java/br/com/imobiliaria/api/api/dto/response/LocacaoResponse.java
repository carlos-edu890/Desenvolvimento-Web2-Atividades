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
public class LocacaoResponse {

    private Integer id;
    private ImovelResponse imovel;
    private ClienteResponse inquilino;
    private Boolean ativo;
    private LocalDate dataFim;
    private LocalDate dataInicio;
    private Integer diaVencimento;
    private BigDecimal percMulta;
    private BigDecimal valorAluguel;
    private String obs;
}
