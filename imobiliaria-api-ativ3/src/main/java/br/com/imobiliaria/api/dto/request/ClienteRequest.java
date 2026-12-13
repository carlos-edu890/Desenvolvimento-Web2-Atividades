package br.com.imobiliaria.api.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(

    @NotBlank
    @Size(max = 255)
    String nomeCliente,

    @NotBlank
    @Pattern(regexp = "\\d{11}")
    String cpf,

    @NotBlank
    @Size(max = 12)
    String telefone,

    @NotBlank
    @Email
    @Size(max = 100)
    String email,

    @Past
    LocalDate dtNascimento
) {}
