package br.com.imobiliaria.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.dto.response.ClienteResponse;
import br.com.imobiliaria.domain.model.Cliente;

@Service
public class ClienteConversaoService {

    public Cliente toEntity(ClienteRequest request) {
        if (request == null) return null;
        Cliente cliente = new Cliente();
        cliente.setNomeCliente(request.nomeCliente());
        cliente.setCpf(request.cpf());
        cliente.setTelefone(request.telefone());
        cliente.setEmail(request.email());
        cliente.setDtNascimento(request.dtNascimento());
        return cliente;
    }

    public ClienteResponse toResponse(Cliente cliente) {
        if (cliente == null) return null;
        return new ClienteResponse(
            cliente.getId(),
            cliente.getNomeCliente(),
            cliente.getCpf(),
            cliente.getTelefone(),
            cliente.getEmail(),
            cliente.getDtNascimento()
        );
    }

    public List<ClienteResponse> toResponseList(List<Cliente> clientes) {
        if (clientes == null) return List.of();
        return clientes.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ClienteRequest toRequest(Cliente cliente) {
        if (cliente == null) return null;
        return new ClienteRequest(
            cliente.getNomeCliente(),
            cliente.getCpf(),
            cliente.getTelefone(),
            cliente.getEmail(),
            cliente.getDtNascimento()
        );
    }
}
