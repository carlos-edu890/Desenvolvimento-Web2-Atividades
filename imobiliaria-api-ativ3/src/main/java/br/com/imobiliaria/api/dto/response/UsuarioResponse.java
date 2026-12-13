package br.com.imobiliaria.api.dto.response;

import java.util.Set;

public record UsuarioResponse(
    Integer id,
    String login,
    Set<String> perfis,
    Integer clienteId
) {
}

