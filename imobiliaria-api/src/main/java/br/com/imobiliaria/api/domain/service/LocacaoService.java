package br.com.imobiliaria.api.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.repository.LocacaoRepository;
import br.com.imobiliaria.api.api.dto.LocacaoDTO;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;

@Service
public class LocacaoService {

    private final LocacaoRepository locacaoRepository;
    private final ClienteService clienteService;
    private final ImovelService imovelService;

    public LocacaoService(LocacaoRepository locacaoRepository, ClienteService clienteService, ImovelService imovelService) {
        this.locacaoRepository = locacaoRepository;
        this.clienteService = clienteService;
        this.imovelService = imovelService;
    }

    public List<Locacao> listar() {
        return locacaoRepository.findAll();
    }

    public Locacao buscarPorId(Integer id) {
        return locacaoRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Locacao de id " + id + " nao foi encontrada."));
    }

    @Transactional
    public Locacao salvar(LocacaoDTO locacaoDTO) {
        locacaoDTO = associarEntidadesExistentes(locacaoDTO);

        Locacao locacao = toEntity(locacaoDTO);

        return locacaoRepository.save(locacao);
    }

    @Transactional
    public Locacao atualizar(Integer id, LocacaoDTO locacaoDTO) {
        buscarPorId(id);
        locacaoDTO.setId(id);
        associarEntidadesExistentes(locacaoDTO);
        return salvar(locacaoDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        locacaoRepository.delete(buscarPorId(id));
    }

    private LocacaoDTO associarEntidadesExistentes(LocacaoDTO locacaoDTO) {
        if (locacaoDTO.getImovel() == null) {
            throw new IllegalArgumentException("O imóvel da locação é obrigatório.");
        }
        if (locacaoDTO.getInquilino() == null) {
            throw new IllegalArgumentException("O inquilino da locação é obrigatório.");
        }

        locacaoDTO.setImovel(imovelService.buscarPorEndereco(locacaoDTO.getImovel()));
        locacaoDTO.setInquilino(clienteService.buscarPorCpf(locacaoDTO.getInquilino().getCpf()));
        return locacaoDTO;
    }

    public boolean existeId(Integer id) {
        return locacaoRepository.existsById(id);
    }

    private Locacao toEntity(LocacaoDTO locacaoDTO) {
        Locacao locacao = new Locacao();
        locacao.setId(locacaoDTO.getId());
        locacao.setImovel(imovelService.toEntityFromDTO(locacaoDTO.getImovel()));
        locacao.setInquilino(clienteService.toEntityFromDTO(locacaoDTO.getInquilino()));
        locacao.setAtivo(locacaoDTO.getAtivo());
        locacao.setDataFim(locacaoDTO.getDataFim());
        locacao.setDataInicio(locacaoDTO.getDataInicio());
        locacao.setDiaVencimento(locacaoDTO.getDiaVencimento());
        locacao.setPercMulta(locacaoDTO.getPercMulta());
        locacao.setValorAluguel(locacaoDTO.getValorAluguel());
        locacao.setObs(locacaoDTO.getObs());
        return locacao;
    }
}
