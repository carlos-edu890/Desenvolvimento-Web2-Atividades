package br.com.imobiliaria.api.api.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClienteResponse {

    private Integer id;
    private String nomeCliente;
    private String cpf;
    private String telefone;
    private String email;
    private LocalDate dtNascimento;
}
