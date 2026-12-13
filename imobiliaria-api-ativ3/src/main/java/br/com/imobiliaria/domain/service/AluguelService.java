package br.com.imobiliaria.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.dto.request.AluguelRequest;
import br.com.imobiliaria.api.dto.response.AluguelResponse;
import br.com.imobiliaria.api.mapper.AluguelMapperAdapter;
import br.com.imobiliaria.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.domain.model.Aluguel;
import br.com.imobiliaria.domain.model.Locacao;
import br.com.imobiliaria.domain.repository.AluguelRepository;

@Service
public class AluguelService {

    private final AluguelRepository aluguelRepository;
    private final LocacaoService locacaoService;
    private final AluguelMapperAdapter aluguelMapperAdapter;

    public AluguelService(AluguelRepository aluguelRepository,
                          LocacaoService locacaoService,
                          AluguelMapperAdapter aluguelMapperAdapter) {
        this.aluguelRepository = aluguelRepository;
        this.locacaoService = locacaoService;
        this.aluguelMapperAdapter = aluguelMapperAdapter;
    }

    public List<AluguelResponse> listar() {
        return aluguelMapperAdapter.toResponseList(aluguelRepository.findAll());
    }

    public AluguelResponse buscarPorId(Integer id) {
        Aluguel aluguel = aluguelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Aluguel de id " + id + " não foi encontrado."));
        return aluguelMapperAdapter.toResponse(aluguel);
    }

    public List<AluguelResponse> buscarPorLocacao(Integer locacaoId) {
        return aluguelMapperAdapter.toResponseList(aluguelRepository.findByLocacaoId(locacaoId));
    }

    @Transactional
    public AluguelResponse salvar(AluguelRequest request) {
        if (request.locacaoId() == null) {
            throw new IllegalArgumentException("O ID da locação é obrigatório.");
        }
        Locacao locacao = locacaoService.buscarEntidadePorId(request.locacaoId());

        Aluguel aluguel = aluguelMapperAdapter.toEntity(request);
        aluguel.setLocacao(locacao);

        Aluguel salvo = aluguelRepository.save(aluguel);
        return aluguelMapperAdapter.toResponse(salvo);
    }

    @Transactional
    public AluguelResponse atualizar(Integer id, AluguelRequest request) {
        Aluguel aluguelExistente = aluguelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Aluguel de id " + id + " não foi encontrado."));

        if (request.locacaoId() == null) {
            throw new IllegalArgumentException("O ID da locação é obrigatório.");
        }
        Locacao locacao = locacaoService.buscarEntidadePorId(request.locacaoId());

        aluguelExistente.setLocacao(locacao);
        aluguelExistente.setDtVencimento(request.dtVencimento());
        aluguelExistente.setValorPago(request.valorPago());
        aluguelExistente.setObs(request.obs());

        Aluguel atualizado = aluguelRepository.save(aluguelExistente);
        return aluguelMapperAdapter.toResponse(atualizado);
    }

    @Transactional
    public void excluir(Integer id) {
        Aluguel aluguel = aluguelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Aluguel de id " + id + " não foi encontrado."));
        aluguelRepository.delete(aluguel);
    }

    public boolean existeId(Integer id) {
        return aluguelRepository.existsById(id);
    }
}
