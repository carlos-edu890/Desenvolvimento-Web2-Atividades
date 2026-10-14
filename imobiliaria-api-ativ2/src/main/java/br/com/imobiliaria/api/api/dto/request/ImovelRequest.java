package br.com.imobiliaria.api.api.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ImovelRequest {

    @NotBlank
    @Size(max = 50)
    private String tipoImovel;

    @NotBlank
    @Size(max = 255)
    private String endereco;

    @NotBlank
    @Size(max = 10)
    private String cep;

    @NotNull
    @Min(0)
    private Integer dormitorios;

    @NotNull
    @Min(0)
    private Integer banheiros;

    @NotNull
    @Min(0)
    private Integer suites;

    @NotNull
    @Min(1)
    private Integer metragem;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal valorAluguelSug;

    private String obs;
}
