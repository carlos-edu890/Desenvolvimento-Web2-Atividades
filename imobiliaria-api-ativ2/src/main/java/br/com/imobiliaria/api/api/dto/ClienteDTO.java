package br.com.imobiliaria.api.api.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class ClienteDTO { 

    private Integer id;

    @NotBlank @Size(max = 255) private String nomeCliente;
                           
    @NotBlank @Pattern(regexp = "\\d{11}") private String cpf;
                           
    @NotBlank @Size(max = 12) private String telefone;
                           
    @NotBlank @Email @Size(max = 100) private String email;
                           
    @Past private LocalDate dtNascimento;

    public ClienteDTO(String nomeCliente, String cpf, String telefone, String email, LocalDate dtNascimento) {
        this.nomeCliente = nomeCliente;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
        this.dtNascimento = dtNascimento;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDtNascimento(LocalDate dtNascimento) {
        this.dtNascimento = dtNascimento;
    }

    public Integer getId() {
        return id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public String getCpf() {
        return cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDtNascimento() {
        return dtNascimento;
    }

}
