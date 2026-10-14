package br.com.imobiliaria.api.api.dto.response;

import java.time.OffsetDateTime;
import java.util.Map;

public record ProblemaResponse(

    OffsetDateTime dataHora, int status, String titulo,
                               
    String detalhe, Map<String, String> campos

) { }
