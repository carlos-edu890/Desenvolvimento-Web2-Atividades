package br.com.imobiliaria.api.domain.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.api.dto.ImovelDTO;
import br.com.imobiliaria.api.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.api.dto.response.ImovelResponse;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.exception.ImovelPossuiLocacoesException;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.repository.ImovelRepository;
import br.com.imobiliaria.api.domain.repository.LocacaoRepository;
import br.com.imobiliaria.api.domain.service.conversoes.ImovelConversaoService;

@Service
public class ImovelService {

    private final ImovelRepository imovelRepository;
    private final LocacaoRepository locacaoRepository;
    private final ImovelConversaoService imovelConversaoService;

    public ImovelService(ImovelRepository imovelRepository,
                         LocacaoRepository locacaoRepository,
                         ImovelConversaoService imovelConversaoService) {
        this.imovelRepository = imovelRepository;
        this.locacaoRepository = locacaoRepository;
        this.imovelConversaoService = imovelConversaoService;
    }

    public List<ImovelResponse> listar() {
        return imovelConversaoService.toResponseList(imovelRepository.findAll());
    }

    public List<ImovelResponse> paginacao(Pageable pageable) {
        return imovelConversaoService.toResponseList(imovelRepository.findAll(pageable).getContent());
    }

    public ImovelResponse buscarPorId(Integer id) {
        return imovelConversaoService.toResponse(buscarEntidadePorId(id));
    }

    public Imovel buscarEntidadePorId(Integer id) {
        return imovelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de id " + id + " nao foi encontrado."));
    }

    public ImovelDTO buscarPorEndereco(ImovelDTO imovelDTO) {
        Imovel imovel = buscarEntidadePorEndereco(imovelDTO.getEndereco());
        return imovelConversaoService.toDTO(imovel);
    }

    public Imovel buscarEntidadePorEndereco(String endereco) {
        return imovelRepository.findByEndereco(endereco).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de endereco " + endereco + " nao foi encontrado."));
    }

    @Transactional
    public ImovelResponse salvar(ImovelRequest imovelRequest) {
        Imovel imovel = imovelConversaoService.toEntity(imovelRequest);
        Imovel salvo = imovelRepository.save(imovel);
        return imovelConversaoService.toResponse(salvo);
    }

    @Transactional
    public Imovel salvar(ImovelDTO imovelDTO) {
        Imovel imovel = imovelConversaoService.toEntityFromDTO(imovelDTO);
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
        return imovelConversaoService.toResponse(atualizado);
    }

    @Transactional
    public Imovel atualizar(Integer id, ImovelDTO imovelDTO) {
        buscarEntidadePorId(id);
        imovelDTO.setId(id);
        return salvar(imovelDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        Imovel imovel = buscarEntidadePorId(id);
        List<Locacao> ativasOuFuturas = locacaoRepository.findAtivasOuFuturasPorImovel(imovel.getId(), LocalDate.now());
        if (!ativasOuFuturas.isEmpty()) {
            throw new ImovelPossuiLocacoesException(
                "Não é permitido excluir o imóvel de id " + id + ", pois ele possui locações ativas ou futuras cadastradas."
            );
        }
        imovelRepository.delete(imovel);
    }

    public boolean existeId(Integer id) {
        return imovelRepository.existsById(id);
    }

    public Imovel toEntityFromDTO(ImovelDTO imovelDTO) {
        return imovelConversaoService.toEntityFromDTO(imovelDTO);
    }
}
