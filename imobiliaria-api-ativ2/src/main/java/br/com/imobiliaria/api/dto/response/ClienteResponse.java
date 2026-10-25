package br.com.imobiliaria.api.dto.response;

import java.time.LocalDate;

public record ClienteResponse (

    Integer id,
    String nomeCliente,
    String cpf,
    String telefone,
    String email,
    LocalDate dtNascimento
) {}
