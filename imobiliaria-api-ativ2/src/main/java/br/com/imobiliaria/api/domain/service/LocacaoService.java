package br.com.imobiliaria.api.domain.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.api.dto.LocacaoDTO;
import br.com.imobiliaria.api.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.api.domain.exception.ConflitoLocacaoException;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.exception.PeriodoInvalidoException;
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

        validarPeriodo(locacaoRequest.getDataInicio(), locacaoRequest.getDataFim());

        boolean ativo = Boolean.TRUE.equals(locacaoRequest.getAtivo());
        if (ativo) {
            validarDisponibilidadeImovel(imovel.getId(), locacaoRequest.getDataInicio(), locacaoRequest.getDataFim(), null);
        }

        BigDecimal valorCalculado = calcularValorTotal(imovel, locacaoRequest.getDataInicio(), locacaoRequest.getDataFim());

        Locacao locacao = locacaoConversaoService.toEntity(locacaoRequest);
        locacao.setImovel(imovel);
        locacao.setInquilino(inquilino);
        locacao.setValorAluguel(valorCalculado);

        Locacao salva = locacaoRepository.save(locacao);
        return locacaoConversaoService.toResponse(salva);
    }

    @Transactional
    public Locacao salvar(LocacaoDTO locacaoDTO) {
        locacaoDTO = associarEntidadesExistentes(locacaoDTO);
        Imovel imovel = imovelService.buscarEntidadePorEndereco(locacaoDTO.getImovel().getEndereco());

        validarPeriodo(locacaoDTO.getDataInicio(), locacaoDTO.getDataFim());

        boolean ativo = Boolean.TRUE.equals(locacaoDTO.getAtivo());
        if (ativo) {
            validarDisponibilidadeImovel(imovel.getId(), locacaoDTO.getDataInicio(), locacaoDTO.getDataFim(), locacaoDTO.getId());
        }

        BigDecimal valorCalculado = calcularValorTotal(imovel, locacaoDTO.getDataInicio(), locacaoDTO.getDataFim());
        locacaoDTO.setValorAluguel(valorCalculado);

        Locacao locacao = locacaoConversaoService.toEntityFromDTO(locacaoDTO);
        locacao.setImovel(imovel);
        locacao.setValorAluguel(valorCalculado);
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

        validarPeriodo(locacaoRequest.getDataInicio(), locacaoRequest.getDataFim());

        boolean ativo = Boolean.TRUE.equals(locacaoRequest.getAtivo());
        if (ativo) {
            validarDisponibilidadeImovel(imovel.getId(), locacaoRequest.getDataInicio(), locacaoRequest.getDataFim(), id);
        }

        BigDecimal valorCalculado = calcularValorTotal(imovel, locacaoRequest.getDataInicio(), locacaoRequest.getDataFim());

        locacaoExistente.setImovel(imovel);
        locacaoExistente.setInquilino(inquilino);
        locacaoExistente.setAtivo(locacaoRequest.getAtivo());
        locacaoExistente.setDataFim(locacaoRequest.getDataFim());
        locacaoExistente.setDataInicio(locacaoRequest.getDataInicio());
        locacaoExistente.setDiaVencimento(locacaoRequest.getDiaVencimento());
        locacaoExistente.setPercMulta(locacaoRequest.getPercMulta());
        locacaoExistente.setValorAluguel(valorCalculado);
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

    public void validarDisponibilidadeImovel(Integer imovelId, LocalDate dataInicio, LocalDate dataFim, Integer ignorarId) {
        List<Locacao> conflitantes = locacaoRepository.findConflitantes(imovelId, dataInicio, dataFim, ignorarId);
        if (!conflitantes.isEmpty()) {
            throw new ConflitoLocacaoException("Já existe locação confirmada para este imóvel no período informado ("
                    + dataInicio + " até " + dataFim + ").");
        }
    }

    public void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new PeriodoInvalidoException("As datas de início e fim da locação são obrigatórias.");
        }
        if (!dataFim.isAfter(dataInicio)) {
            throw new PeriodoInvalidoException("A data final deve ser posterior à data inicial.");
        }
    }

    public BigDecimal calcularValorTotal(Imovel imovel, LocalDate dataInicio, LocalDate dataFim) {
        if (imovel == null || imovel.getValorAluguelSug() == null) {
            throw new IllegalArgumentException("O imóvel deve possuir um valor de diária/aluguel sugerido cadastrado.");
        }
        long quantidadeDiarias = ChronoUnit.DAYS.between(dataInicio, dataFim);
        return imovel.getValorAluguelSug().multiply(BigDecimal.valueOf(quantidadeDiarias));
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
