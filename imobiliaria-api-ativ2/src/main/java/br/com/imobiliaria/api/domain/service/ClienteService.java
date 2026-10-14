package br.com.imobiliaria.api.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.api.dto.ClienteDTO;
import br.com.imobiliaria.api.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.api.dto.response.ClienteResponse;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.model.Cliente;
import br.com.imobiliaria.api.domain.repository.ClienteRepository;
import br.com.imobiliaria.api.domain.service.conversoes.ClienteConversaoService;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteConversaoService clienteConversaoService;

    public ClienteService(ClienteRepository clienteRepository, ClienteConversaoService clienteConversaoService) {
        this.clienteRepository = clienteRepository;
        this.clienteConversaoService = clienteConversaoService;
    }

    public List<ClienteResponse> listar() {
        return clienteConversaoService.toResponseList(clienteRepository.findAll());
    }

    public ClienteResponse buscarPorId(Integer id) {
        return clienteConversaoService.toResponse(buscarEntidadePorId(id));
    }

    public Cliente buscarEntidadePorId(Integer id) {
        return clienteRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Cliente de id " + id + " nao foi encontrado."));
    }

    public ClienteDTO buscarPorCpf(String cpf) {
        Cliente cliente = buscarEntidadePorCpf(cpf);
        return clienteConversaoService.toDTO(cliente);
    }

    public Cliente buscarEntidadePorCpf(String cpf) {
        return clienteRepository.findByCpf(cpf).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Cliente de CPF " + cpf + " nao foi encontrado."));
    }

    @Transactional
    public ClienteResponse salvar(ClienteRequest clienteRequest) {
        Cliente cliente = clienteConversaoService.toEntity(clienteRequest);
        Cliente salvo = clienteRepository.save(cliente);
        return clienteConversaoService.toResponse(salvo);
    }

    @Transactional
    public Cliente salvar(ClienteDTO clienteDTO) {
        Cliente cliente = clienteConversaoService.toEntityFromDTO(clienteDTO);
        return clienteRepository.save(cliente);
    }

    @Transactional
    public ClienteResponse atualizar(Integer id, ClienteRequest clienteRequest) {
        Cliente clienteExistente = buscarEntidadePorId(id);
        clienteExistente.setNomeCliente(clienteRequest.getNomeCliente());
        clienteExistente.setCpf(clienteRequest.getCpf());
        clienteExistente.setTelefone(clienteRequest.getTelefone());
        clienteExistente.setEmail(clienteRequest.getEmail());
        clienteExistente.setDtNascimento(clienteRequest.getDtNascimento());
        Cliente atualizado = clienteRepository.save(clienteExistente);
        return clienteConversaoService.toResponse(atualizado);
    }

    @Transactional
    public Cliente atualizar(Integer id, ClienteDTO clienteDTO) {
        buscarEntidadePorId(id);
        clienteDTO.setId(id);
        return salvar(clienteDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        clienteRepository.delete(buscarEntidadePorId(id));
    }

    public boolean existeId(Integer id) {
        return clienteRepository.existsById(id);
    }

    public Cliente toEntityFromDTO(ClienteDTO clienteDTO) {
        return clienteConversaoService.toEntityFromDTO(clienteDTO);
    }
}
