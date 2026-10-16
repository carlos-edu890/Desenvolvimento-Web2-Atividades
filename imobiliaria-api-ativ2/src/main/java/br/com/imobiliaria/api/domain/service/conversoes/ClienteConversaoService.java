package br.com.imobiliaria.api.domain.service.conversoes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.imobiliaria.api.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.api.dto.response.ClienteResponse;
import br.com.imobiliaria.api.domain.model.Cliente;

@Service
public class ClienteConversaoService {

    public Cliente toEntity(ClienteRequest request) {
        if (request == null) return null;
        Cliente cliente = new Cliente();
        cliente.setNomeCliente(request.getNomeCliente());
        cliente.setCpf(request.getCpf());
        cliente.setTelefone(request.getTelefone());
        cliente.setEmail(request.getEmail());
        cliente.setDtNascimento(request.getDtNascimento());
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
