package br.com.imobiliaria.domain.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.api.mapper.LocacaoMapperAdapter;
import br.com.imobiliaria.domain.exception.ConflitoLocacaoException;
import br.com.imobiliaria.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.domain.exception.PeriodoInvalidoException;
import br.com.imobiliaria.domain.model.Cliente;
import br.com.imobiliaria.domain.model.Imovel;
import br.com.imobiliaria.domain.model.Locacao;
import br.com.imobiliaria.domain.model.StatusLocacao;
import br.com.imobiliaria.domain.repository.LocacaoRepository;

@Service
public class LocacaoService {

    private final LocacaoRepository locacaoRepository;
    private final ClienteService clienteService;
    private final ImovelService imovelService;
    private final LocacaoMapperAdapter locacaoMapperAdapter;

    public LocacaoService(LocacaoRepository locacaoRepository,
                          ClienteService clienteService,
                          ImovelService imovelService,
                          LocacaoMapperAdapter locacaoMapperAdapter) {
        this.locacaoRepository = locacaoRepository;
        this.clienteService = clienteService;
        this.imovelService = imovelService;
        this.locacaoMapperAdapter = locacaoMapperAdapter;
    }

    public List<LocacaoResponse> listar() {
        return locacaoMapperAdapter.toResponseList(locacaoRepository.findAll());
    }

    public List<LocacaoResponse> listarPorCliente(Integer clienteId) {
        return locacaoMapperAdapter.toResponseList(locacaoRepository.findByInquilinoId(clienteId));
    }

    public LocacaoResponse buscarPorId(Integer id) {
        return locacaoMapperAdapter.toResponse(buscarEntidadePorId(id));
    }

    public Locacao buscarEntidadePorId(Integer id) {
        return locacaoRepository.findById(id).orElseThrow(() ->
            new EntidadeNaoEncontradaException("Locacao de id " + id + " nao foi encontrada."));
    }

    @Transactional
    public LocacaoResponse salvar(LocacaoRequest locacaoRequest) {
        DadosLocacao dados = prepararDadosLocacao(locacaoRequest, null);

        Locacao locacao = locacaoMapperAdapter.toEntity(locacaoRequest);
        locacao.setImovel(dados.imovel());
        locacao.setInquilino(dados.inquilino());
        locacao.setValorAluguel(dados.valorAluguel());

        Locacao salva = locacaoRepository.save(locacao);
        return locacaoMapperAdapter.toResponse(salva);
    }

    @Transactional
    public LocacaoResponse atualizar(Integer id, LocacaoRequest locacaoRequest) {
        Locacao locacaoExistente = buscarEntidadePorId(id);
        DadosLocacao dados = prepararDadosLocacao(locacaoRequest, id);

        locacaoExistente.setImovel(dados.imovel());
        locacaoExistente.setInquilino(dados.inquilino());
        locacaoExistente.setAtivo(locacaoRequest.ativo());
        locacaoExistente.setDataFim(locacaoRequest.dataFim());
        locacaoExistente.setDataInicio(locacaoRequest.dataInicio());
        locacaoExistente.setDiaVencimento(locacaoRequest.diaVencimento());
        locacaoExistente.setPercMulta(locacaoRequest.percMulta());
        locacaoExistente.setValorAluguel(dados.valorAluguel());
        locacaoExistente.setObs(locacaoRequest.obs());

        Locacao atualizada = locacaoRepository.save(locacaoExistente);
        return locacaoMapperAdapter.toResponse(atualizada);
    }

    @Transactional
    public void excluir(Integer id) {
        locacaoRepository.delete(buscarEntidadePorId(id));
    }

    public void validarDisponibilidadeImovel(Integer imovelId, StatusLocacao ativo, LocalDate dataInicio, LocalDate dataFim, Integer ignorarId) {
        List<Locacao> conflitantes = locacaoRepository.findConflitantes(imovelId, ativo, dataInicio, dataFim, ignorarId);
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

    public boolean existeId(Integer id) {
        return locacaoRepository.existsById(id);
    }

    private DadosLocacao prepararDadosLocacao(LocacaoRequest locacaoRequest, Integer idLocacaoIgnorada) {
        if (locacaoRequest.imovel() == null) {
            throw new IllegalArgumentException("O imóvel da locação é obrigatório.");
        }
        if (locacaoRequest.inquilino() == null) {
            throw new IllegalArgumentException("O inquilino da locação é obrigatório.");
        }

        Imovel imovel = imovelService.buscarEntidadePorEndereco(locacaoRequest.imovel().endereco());
        Cliente inquilino = clienteService.buscarEntidadePorCpf(locacaoRequest.inquilino().cpf());
        validarPeriodo(locacaoRequest.dataInicio(), locacaoRequest.dataFim());

        if (StatusLocacao.ATIVO.equals(locacaoRequest.ativo())) {
            validarDisponibilidadeImovel(
                    imovel.getId(), locacaoRequest.ativo(), locacaoRequest.dataInicio(), locacaoRequest.dataFim(), idLocacaoIgnorada);
        }

        BigDecimal valorAluguel = calcularValorTotal(imovel, locacaoRequest.dataInicio(), locacaoRequest.dataFim());
        return new DadosLocacao(imovel, inquilino, valorAluguel);
    }

    private record DadosLocacao(Imovel imovel, Cliente inquilino, BigDecimal valorAluguel) {
    }
}
