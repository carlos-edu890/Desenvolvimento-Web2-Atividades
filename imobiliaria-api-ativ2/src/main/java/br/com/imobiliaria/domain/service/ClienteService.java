package br.com.imobiliaria.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.dto.response.ClienteResponse;
import br.com.imobiliaria.api.mapper.ClienteMapperAdapter;
import br.com.imobiliaria.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.domain.model.Cliente;
import br.com.imobiliaria.domain.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapperAdapter clienteMapperAdapter;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapperAdapter clienteMapperAdapter) {
        this.clienteRepository = clienteRepository;
        this.clienteMapperAdapter = clienteMapperAdapter;
    }

    public List<ClienteResponse> listar() {
        return clienteMapperAdapter.toResponseList(clienteRepository.findAll());
    }

    public ClienteResponse buscarPorId(Integer id) {
        return clienteMapperAdapter.toResponse(buscarEntidadePorId(id));
    }

    public Cliente buscarEntidadePorId(Integer id) {
        return clienteRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Cliente de id " + id + " nao foi encontrado."));
    }

    public ClienteResponse buscarPorCpf(String cpf) {
        Cliente cliente = buscarEntidadePorCpf(cpf);
        return clienteMapperAdapter.toResponse(cliente);
    }

    public Cliente buscarEntidadePorCpf(String cpf) {
        return clienteRepository.findByCpf(cpf).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Cliente de CPF " + cpf + " nao foi encontrado."));
    }

    @Transactional
    public ClienteResponse salvar(ClienteRequest clienteRequest) {
        Cliente cliente = clienteMapperAdapter.toEntity(clienteRequest);
        Cliente salvo = clienteRepository.save(cliente);
        return clienteMapperAdapter.toResponse(salvo);
    }

    @Transactional
    public ClienteResponse atualizar(Integer id, ClienteRequest clienteRequest) {
        Cliente clienteExistente = buscarEntidadePorId(id);
        clienteExistente.setNomeCliente(clienteRequest.nomeCliente());
        clienteExistente.setCpf(clienteRequest.cpf());
        clienteExistente.setTelefone(clienteRequest.telefone());
        clienteExistente.setEmail(clienteRequest.email());
        clienteExistente.setDtNascimento(clienteRequest.dtNascimento());
        Cliente atualizado = clienteRepository.save(clienteExistente);
        return clienteMapperAdapter.toResponse(atualizado);
    }

    @Transactional
    public void excluir(Integer id) {
        clienteRepository.delete(buscarEntidadePorId(id));
    }

    public boolean existeId(Integer id) {
        return clienteRepository.existsById(id);
    }
}
