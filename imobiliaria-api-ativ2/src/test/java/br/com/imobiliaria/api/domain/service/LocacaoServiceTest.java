package br.com.imobiliaria.api.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.imobiliaria.api.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.api.domain.exception.ConflitoLocacaoException;
import br.com.imobiliaria.api.domain.exception.PeriodoInvalidoException;
import br.com.imobiliaria.api.domain.model.Cliente;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.repository.LocacaoRepository;
import br.com.imobiliaria.api.domain.service.conversoes.LocacaoConversaoService;

@ExtendWith(MockitoExtension.class)
class LocacaoServiceTest {

    @Mock
    private LocacaoRepository locacaoRepository;

    @Mock
    private ClienteService clienteService;

    @Mock
    private ImovelService imovelService;

    @Mock
    private LocacaoConversaoService locacaoConversaoService;

    @InjectMocks
    private LocacaoService locacaoService;

    private Imovel imovel;
    private Cliente inquilino;

    @BeforeEach
    void setUp() {
        imovel = new Imovel(1, "Apartamento", "Rua das Flores, 123", "12345-000", 2, 1, 0, 60, BigDecimal.valueOf(150), "Obs");
        inquilino = new Cliente(1, "Fulano", "12345678901", "999999999", "fulano@email.com", LocalDate.of(1990, 1, 1));
    }

    @Test
    void deveCalcularValorTotalAutomaticamenteComBaseNasDiariasEValorSugerido() {
        LocalDate dataInicio = LocalDate.of(2026, 11, 1);
        LocalDate dataFim = LocalDate.of(2026, 11, 11); // 10 diárias: 10 * 150 = 1500

        LocacaoRequest request = new LocacaoRequest(
            new ImovelRequest(),
            new ClienteRequest(),
            true,
            dataFim,
            dataInicio,
            10,
            BigDecimal.ZERO,
            BigDecimal.valueOf(9999), // valor informado pelo cliente que deve ser sobrescrito
            null
        );
        request.getImovel().setEndereco("Rua das Flores, 123");
        request.getInquilino().setCpf("12345678901");

        Locacao entity = new Locacao();
        LocacaoResponse response = new LocacaoResponse(1, null, null, true, dataFim, dataInicio, 10, BigDecimal.ZERO, BigDecimal.valueOf(1500), null);

        when(imovelService.buscarEntidadePorEndereco("Rua das Flores, 123")).thenReturn(imovel);
        when(clienteService.buscarEntidadePorCpf("12345678901")).thenReturn(inquilino);
        when(locacaoRepository.findConflitantes(1, dataInicio, dataFim, null)).thenReturn(Collections.emptyList());
        when(locacaoConversaoService.toEntity(request)).thenReturn(entity);
        when(locacaoRepository.save(entity)).thenReturn(entity);
        when(locacaoConversaoService.toResponse(entity)).thenReturn(response);

        LocacaoResponse resultado = locacaoService.salvar(request);

        assertEquals(BigDecimal.valueOf(1500), entity.getValorAluguel());
        assertEquals(BigDecimal.valueOf(1500), resultado.getValorAluguel());
        verify(locacaoRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoQuandoHouverConflitoDePeriodoParaOMesmoImovel() {
        LocalDate dataInicio = LocalDate.of(2026, 11, 1);
        LocalDate dataFim = LocalDate.of(2026, 11, 10);

        LocacaoRequest request = new LocacaoRequest(
            new ImovelRequest(),
            new ClienteRequest(),
            true,
            dataFim,
            dataInicio,
            10,
            BigDecimal.ZERO,
            BigDecimal.valueOf(100),
            null
        );
        request.getImovel().setEndereco("Rua das Flores, 123");
        request.getInquilino().setCpf("12345678901");

        when(imovelService.buscarEntidadePorEndereco("Rua das Flores, 123")).thenReturn(imovel);
        when(clienteService.buscarEntidadePorCpf("12345678901")).thenReturn(inquilino);
        when(locacaoRepository.findConflitantes(1, dataInicio, dataFim, null)).thenReturn(List.of(new Locacao()));

        assertThrows(ConflitoLocacaoException.class, () -> locacaoService.salvar(request));
        verify(locacaoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoDataFinalNaoForPosteriorADataInicial() {
        LocalDate dataInicio = LocalDate.of(2026, 11, 10);
        LocalDate dataFim = LocalDate.of(2026, 11, 10); // Mesma data ou anterior

        LocacaoRequest request = new LocacaoRequest(
            new ImovelRequest(),
            new ClienteRequest(),
            true,
            dataFim,
            dataInicio,
            10,
            BigDecimal.ZERO,
            BigDecimal.valueOf(100),
            null
        );
        request.getImovel().setEndereco("Rua das Flores, 123");
        request.getInquilino().setCpf("12345678901");

        when(imovelService.buscarEntidadePorEndereco("Rua das Flores, 123")).thenReturn(imovel);
        when(clienteService.buscarEntidadePorCpf("12345678901")).thenReturn(inquilino);

        assertThrows(PeriodoInvalidoException.class, () -> locacaoService.salvar(request));
        verify(locacaoRepository, never()).save(any());
    }
}
