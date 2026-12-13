package br.com.imobiliaria.domain.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.dto.request.ImovelFiltroRequest;
import br.com.imobiliaria.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.dto.response.ImovelResponse;
import br.com.imobiliaria.api.mapper.ImovelMapperAdapter;
import br.com.imobiliaria.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.domain.exception.ImovelPossuiLocacoesException;
import br.com.imobiliaria.domain.model.Imovel;
import br.com.imobiliaria.domain.model.Locacao;
import br.com.imobiliaria.domain.model.StatusLocacao;
import br.com.imobiliaria.domain.repository.ImovelRepository;
import br.com.imobiliaria.domain.repository.LocacaoRepository;

@Service
public class ImovelService {

    private final ImovelRepository imovelRepository;
    private final LocacaoRepository locacaoRepository;
    private final ImovelMapperAdapter imovelMapperAdapter;

    public ImovelService(ImovelRepository imovelRepository,
                         LocacaoRepository locacaoRepository,
                         ImovelMapperAdapter imovelMapperAdapter) {
        this.imovelRepository = imovelRepository;
        this.locacaoRepository = locacaoRepository;
        this.imovelMapperAdapter = imovelMapperAdapter;
    }

    public List<ImovelResponse> listar() {
        return imovelMapperAdapter.toResponseList(imovelRepository.findAll());
    }

    public List<ImovelResponse> paginacao(Pageable pageable) {
        return imovelMapperAdapter.toResponseList(imovelRepository.findAll(pageable).getContent());
    }

    public List<ImovelResponse> pesquisar(ImovelFiltroRequest filtro) {
        Imovel imovel = imovelMapperAdapter.toEntity(filtro);
        if (imovel == null) {
            imovel = new Imovel();
        }

        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        Example<Imovel> example = Example.of(imovel, matcher);

        List<Imovel> imoveisEncontrados = imovelRepository.findAll(example);

        return imovelMapperAdapter.toResponseList(imoveisEncontrados);
    }

    public ImovelResponse buscarPorId(Integer id) {
        return imovelMapperAdapter.toResponse(buscarEntidadePorId(id));
    }

    public Imovel buscarEntidadePorId(Integer id) {
        return imovelRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de id " + id + " nao foi encontrado."));
    }

    public ImovelResponse buscarPorEndereco(ImovelRequest imovelRequest) {
        Imovel imovel = buscarEntidadePorEndereco(imovelRequest.endereco());
        return imovelMapperAdapter.toResponse(imovel);
    }

    public Imovel buscarEntidadePorEndereco(String endereco) {
        return imovelRepository.findByEndereco(endereco).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Imovel de endereco " + endereco + " nao foi encontrado."));
    }

    @Transactional
    public ImovelResponse salvar(ImovelRequest imovelRequest) {
        Imovel imovel = imovelMapperAdapter.toEntity(imovelRequest);
        Imovel salvo = imovelRepository.save(imovel);
        return imovelMapperAdapter.toResponse(salvo);
    }

    @Transactional
    public ImovelResponse atualizar(Integer id, ImovelRequest imovelRequest) {
        Imovel imovelExistente = buscarEntidadePorId(id);
        imovelExistente.setTipoImovel(imovelRequest.tipoImovel());
        imovelExistente.setEndereco(imovelRequest.endereco());
        imovelExistente.setCep(imovelRequest.cep());
        imovelExistente.setDormitorios(imovelRequest.dormitorios());
        imovelExistente.setBanheiros(imovelRequest.banheiros());
        imovelExistente.setSuites(imovelRequest.suites());
        imovelExistente.setMetragem(imovelRequest.metragem());
        imovelExistente.setValorAluguelSug(imovelRequest.valorAluguelSug());
        imovelExistente.setObs(imovelRequest.obs());

        Imovel atualizado = imovelRepository.save(imovelExistente);
        return imovelMapperAdapter.toResponse(atualizado);
    }

    @Transactional
    public void excluir(Integer id) {
        Imovel imovel = buscarEntidadePorId(id);
        List<Locacao> ativasOuFuturas = locacaoRepository.findAtivasOuFuturasPorImovel(imovel.getId(), StatusLocacao.ATIVO, LocalDate.now());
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
}
