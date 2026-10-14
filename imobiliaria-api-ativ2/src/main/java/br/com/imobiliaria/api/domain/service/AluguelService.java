package br.com.imobiliaria.api.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.api.dto.request.AluguelRequest;
import br.com.imobiliaria.api.api.dto.response.AluguelResponse;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.model.Aluguel;
import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.repository.AluguelRepository;
import br.com.imobiliaria.api.domain.service.conversoes.AluguelConversaoService;

@Service
public class AluguelService {

    private final AluguelRepository aluguelRepository;
    private final LocacaoService locacaoService;
    private final AluguelConversaoService aluguelConversaoService;

    public AluguelService(AluguelRepository aluguelRepository,
                          LocacaoService locacaoService,
                          AluguelConversaoService aluguelConversaoService) {
        this.aluguelRepository = aluguelRepository;
        this.locacaoService = locacaoService;
        this.aluguelConversaoService = aluguelConversaoService;
    }

    public List<AluguelResponse> listar() {
        return aluguelConversaoService.toResponseList(aluguelRepository.findAll());
    }

    public AluguelResponse buscarPorId(Integer id) {
        Aluguel aluguel = aluguelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Aluguel de id " + id + " não foi encontrado."));
        return aluguelConversaoService.toResponse(aluguel);
    }

    public List<AluguelResponse> buscarPorLocacao(Integer locacaoId) {
        return aluguelConversaoService.toResponseList(aluguelRepository.findByLocacaoId(locacaoId));
    }

    @Transactional
    public AluguelResponse salvar(AluguelRequest request) {
        if (request.getLocacaoId() == null) {
            throw new IllegalArgumentException("O ID da locação é obrigatório.");
        }
        Locacao locacao = locacaoService.buscarEntidadePorId(request.getLocacaoId());

        Aluguel aluguel = aluguelConversaoService.toEntity(request);
        aluguel.setLocacao(locacao);

        Aluguel salvo = aluguelRepository.save(aluguel);
        return aluguelConversaoService.toResponse(salvo);
    }

    @Transactional
    public AluguelResponse atualizar(Integer id, AluguelRequest request) {
        Aluguel aluguelExistente = aluguelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Aluguel de id " + id + " não foi encontrado."));

        if (request.getLocacaoId() == null) {
            throw new IllegalArgumentException("O ID da locação é obrigatório.");
        }
        Locacao locacao = locacaoService.buscarEntidadePorId(request.getLocacaoId());

        aluguelExistente.setLocacao(locacao);
        aluguelExistente.setDtVencimento(request.getDtVencimento());
        aluguelExistente.setValorPago(request.getValorPago());
        aluguelExistente.setObs(request.getObs());

        Aluguel atualizado = aluguelRepository.save(aluguelExistente);
        return aluguelConversaoService.toResponse(atualizado);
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
