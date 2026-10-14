package br.com.imobiliaria.api.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.api.dto.ImovelDTO;
import br.com.imobiliaria.api.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.api.dto.response.ImovelResponse;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.repository.ImovelRepository;

@Service
public class ImovelService {

    private final ImovelRepository imovelRepository;
    private final ConversaoService conversaoService;

    public ImovelService(ImovelRepository imovelRepository, ConversaoService conversaoService) {
        this.imovelRepository = imovelRepository;
        this.conversaoService = conversaoService;
    }

    public List<ImovelResponse> listar() {
        return conversaoService.toImovelResponseList(imovelRepository.findAll());
    }

    public ImovelResponse buscarPorId(Integer id) {
        return conversaoService.toImovelResponse(buscarEntidadePorId(id));
    }

    public Imovel buscarEntidadePorId(Integer id) {
        return imovelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de id " + id + " nao foi encontrado."));
    }

    public ImovelDTO buscarPorEndereco(ImovelDTO imovelDTO) {
        Imovel imovel = buscarEntidadePorEndereco(imovelDTO.getEndereco());
        return conversaoService.toImovelDTO(imovel);
    }

    public Imovel buscarEntidadePorEndereco(String endereco) {
        return imovelRepository.findByEndereco(endereco).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de endereco " + endereco + " nao foi encontrado."));
    }

    @Transactional
    public ImovelResponse salvar(ImovelRequest imovelRequest) {
        Imovel imovel = conversaoService.toImovelEntity(imovelRequest);
        Imovel salvo = imovelRepository.save(imovel);
        return conversaoService.toImovelResponse(salvo);
    }

    @Transactional
    public Imovel salvar(ImovelDTO imovelDTO) {
        Imovel imovel = conversaoService.toImovelEntityFromDTO(imovelDTO);
        return imovelRepository.save(imovel);
    }

    @Transactional
    public ImovelResponse atualizar(Integer id, ImovelRequest imovelRequest) {
        Imovel imovelExistente = buscarEntidadePorId(id);
        imovelExistente.setTipoImovel(imovelRequest.getTipoImovel());
        imovelExistente.setEndereco(imovelRequest.getEndereco());
        imovelExistente.setCep(imovelRequest.getCep());
        imovelExistente.setDormitorios(imovelRequest.getDormitorios());
        imovelExistente.setBanheiros(imovelRequest.getBanheiros());
        imovelExistente.setSuites(imovelRequest.getSuites());
        imovelExistente.setMetragem(imovelRequest.getMetragem());
        imovelExistente.setValorAluguelSug(imovelRequest.getValorAluguelSug());
        imovelExistente.setObs(imovelRequest.getObs());

        Imovel atualizado = imovelRepository.save(imovelExistente);
        return conversaoService.toImovelResponse(atualizado);
    }

    @Transactional
    public Imovel atualizar(Integer id, ImovelDTO imovelDTO) {
        buscarEntidadePorId(id);
        imovelDTO.setId(id);
        return salvar(imovelDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        imovelRepository.delete(buscarEntidadePorId(id));
    }

    public boolean existeId(Integer id) {
        return imovelRepository.existsById(id);
    }

    public Imovel toEntityFromDTO(ImovelDTO imovelDTO) {
        return conversaoService.toImovelEntityFromDTO(imovelDTO);
    }
}
