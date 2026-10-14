package br.com.imobiliaria.api.domain.service;

import java.util.List;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.domain.model.Cliente;
import br.com.imobiliaria.api.domain.repository.ClienteRepository;
import br.com.imobiliaria.api.api.dto.ClienteDTO;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    public Cliente buscarPorId(Integer id) {
        return clienteRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Cliente de id " + id + " nao foi encontrado."));
    }

    public ClienteDTO buscarPorCpf(String cpf) {
        Cliente cliente = clienteRepository.findByCpf(cpf).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Cliente de CPF " + cpf + " nao foi encontrado."));
        return toDTO(cliente);
    }

    @Transactional
    public Cliente salvar(ClienteDTO clienteDTO) {

        Cliente cliente = toEntity(clienteDTO);

        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente atualizar(Integer id, ClienteDTO clienteDTO) {
        buscarPorId(id);
        clienteDTO.setId(id);
        return salvar(clienteDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        clienteRepository.delete(buscarPorId(id));
    }

    public boolean existeId(Integer id) {
        return clienteRepository.existsById(id);
    }

    private Cliente toEntity(ClienteDTO clienteDTO) {
        return new Cliente(clienteDTO.getId(), clienteDTO.getNomeCliente(), clienteDTO.getCpf(), clienteDTO.getTelefone(),
                clienteDTO.getEmail(), clienteDTO.getDtNascimento());
    }

    private ClienteDTO toDTO(Cliente cliente) {
        return new ClienteDTO(cliente.getId(), cliente.getNomeCliente(), cliente.getCpf(), cliente.getTelefone(),
                cliente.getEmail(), cliente.getDtNascimento());
    }

    public Cliente toEntityFromDTO(ClienteDTO clienteDTO) {
        return toEntity(clienteDTO);
    }
}
