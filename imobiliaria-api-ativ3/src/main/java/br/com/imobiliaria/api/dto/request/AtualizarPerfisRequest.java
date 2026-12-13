package br.com.imobiliaria.api.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotEmpty;

public record AtualizarPerfisRequest(
    @NotEmpty(message = "A lista de perfis não pode estar vazia")
    Set<String> perfis
) {
}

