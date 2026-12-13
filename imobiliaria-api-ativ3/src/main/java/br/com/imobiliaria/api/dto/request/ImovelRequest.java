package br.com.imobiliaria.api.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ImovelRequest(

    @NotBlank
    @Size(max = 50)
    String tipoImovel,

    @NotBlank
    @Size(max = 255)
    String endereco,

    @NotBlank
    @Size(max = 10)
    String cep,

    @NotNull
    @Min(0)
    Integer dormitorios,

    @NotNull
    @Min(0)
    Integer banheiros,

    @NotNull
    @Min(0)
    Integer suites,

    @NotNull
    @Min(1)
    Integer metragem,

    @NotNull
    @DecimalMin("0.0")
    BigDecimal valorAluguelSug,

    String obs
) {}
