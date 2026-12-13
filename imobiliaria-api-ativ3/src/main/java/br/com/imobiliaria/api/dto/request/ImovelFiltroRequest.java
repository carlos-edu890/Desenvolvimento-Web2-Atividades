package br.com.imobiliaria.api.dto.request;

import java.math.BigDecimal;


public record ImovelFiltroRequest(

    String tipoImovel,
    String endereco,
    String cep,
    Integer dormitorios,
    Integer banheiros,
    Integer suites,
    Integer metragem,
    BigDecimal valorAluguelSug,
    String obs
) {}
