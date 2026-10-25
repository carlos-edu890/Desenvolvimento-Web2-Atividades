package br.com.imobiliaria.domain.model;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum StatusLocacao {
    INATIVO(0, "Inativo"),
    ATIVO(1, "Ativo");

    private final int valor;
    private final String descricao;

    StatusLocacao(int valor, String descricao) {
        this.valor = valor;
        this.descricao = descricao;
    }

    public int getValor() {
        return valor;
    }

    public String getDescricao() {
        return descricao;
    }

    // ---------- Jackson: entrada (JSON → enum) ----------
    @JsonCreator
    public static StatusLocacao fromString(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return Arrays.stream(values())
            .filter(s -> s.name().equalsIgnoreCase(valor)
                      || s.descricao.equalsIgnoreCase(valor))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Status inválido: " + valor));
    }

    // ---------- Jackson: saída (enum → JSON) ----------
    @JsonValue
    public String getValorJson() {
        return descricao;
    }
}
