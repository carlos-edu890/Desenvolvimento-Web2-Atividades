package br.com.imobiliaria.api.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.api.dto.LocacaoDTO;
import br.com.imobiliaria.api.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.model.Cliente;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.repository.LocacaoRepository;
import br.com.imobiliaria.api.domain.service.conversoes.LocacaoConversaoService;

@Service
public class LocacaoService {

    private final LocacaoRepository locacaoRepository;
    private final ClienteService clienteService;
    private final ImovelService imovelService;
    private final LocacaoConversaoService locacaoConversaoService;

    public LocacaoService(LocacaoRepository locacaoRepository,
                          ClienteService clienteService,
                          ImovelService imovelService,
                          LocacaoConversaoService locacaoConversaoService) {
        this.locacaoRepository = locacaoRepository;
        this.clienteService = clienteService;
        this.imovelService = imovelService;
        this.locacaoConversaoService = locacaoConversaoService;
    }

    public List<LocacaoResponse> listar() {
        return locacaoConversaoService.toResponseList(locacaoRepository.findAll());
    }

    public LocacaoResponse buscarPorId(Integer id) {
        return locacaoConversaoService.toResponse(buscarEntidadePorId(id));
    }

    public Locacao buscarEntidadePorId(Integer id) {
        return locacaoRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Locacao de id " + id + " nao foi encontrada."));
    }

    @Transactional
    public LocacaoResponse salvar(LocacaoRequest locacaoRequest) {
        if (locacaoRequest.getImovel() == null) {
            throw new IllegalArgumentException("O imóvel da locação é obrigatório.");
        }
        if (locacaoRequest.getInquilino() == null) {
            throw new IllegalArgumentException("O inquilino da locação é obrigatório.");
        }

        Imovel imovel = imovelService.buscarEntidadePorEndereco(locacaoRequest.getImovel().getEndereco());
        Cliente inquilino = clienteService.buscarEntidadePorCpf(locacaoRequest.getInquilino().getCpf());

        Locacao locacao = locacaoConversaoService.toEntity(locacaoRequest);
        locacao.setImovel(imovel);
        locacao.setInquilino(inquilino);

        Locacao salva = locacaoRepository.save(locacao);
        return locacaoConversaoService.toResponse(salva);
    }

    @Transactional
    public Locacao salvar(LocacaoDTO locacaoDTO) {
        locacaoDTO = associarEntidadesExistentes(locacaoDTO);
        Locacao locacao = locacaoConversaoService.toEntityFromDTO(locacaoDTO);
        return locacaoRepository.save(locacao);
    }

    @Transactional
    public LocacaoResponse atualizar(Integer id, LocacaoRequest locacaoRequest) {
        Locacao locacaoExistente = buscarEntidadePorId(id);

        if (locacaoRequest.getImovel() == null) {
            throw new IllegalArgumentException("O imóvel da locação é obrigatório.");
        }
        if (locacaoRequest.getInquilino() == null) {
            throw new IllegalArgumentException("O inquilino da locação é obrigatório.");
        }

        Imovel imovel = imovelService.buscarEntidadePorEndereco(locacaoRequest.getImovel().getEndereco());
        Cliente inquilino = clienteService.buscarEntidadePorCpf(locacaoRequest.getInquilino().getCpf());

        locacaoExistente.setImovel(imovel);
        locacaoExistente.setInquilino(inquilino);
        locacaoExistente.setAtivo(locacaoRequest.getAtivo());
        locacaoExistente.setDataFim(locacaoRequest.getDataFim());
        locacaoExistente.setDataInicio(locacaoRequest.getDataInicio());
        locacaoExistente.setDiaVencimento(locacaoRequest.getDiaVencimento());
        locacaoExistente.setPercMulta(locacaoRequest.getPercMulta());
        locacaoExistente.setValorAluguel(locacaoRequest.getValorAluguel());
        locacaoExistente.setObs(locacaoRequest.getObs());

        Locacao atualizada = locacaoRepository.save(locacaoExistente);
        return locacaoConversaoService.toResponse(atualizada);
    }

    @Transactional
    public Locacao atualizar(Integer id, LocacaoDTO locacaoDTO) {
        buscarEntidadePorId(id);
        locacaoDTO.setId(id);
        associarEntidadesExistentes(locacaoDTO);
        return salvar(locacaoDTO);
    }

    @Transactional
    public void excluir(Integer id) {
        locacaoRepository.delete(buscarEntidadePorId(id));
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
}
