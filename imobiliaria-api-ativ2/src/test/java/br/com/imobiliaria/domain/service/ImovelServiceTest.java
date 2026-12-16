package br.com.imobiliaria.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Example;

import br.com.imobiliaria.api.dto.request.ImovelFiltroRequest;
import br.com.imobiliaria.api.dto.response.ImovelResponse;
import br.com.imobiliaria.api.mapper.ImovelMapperAdapter;
import br.com.imobiliaria.domain.exception.ImovelPossuiLocacoesException;
import br.com.imobiliaria.domain.model.Imovel;
import br.com.imobiliaria.domain.model.Locacao;
import br.com.imobiliaria.domain.model.StatusLocacao;
import br.com.imobiliaria.domain.repository.ImovelRepository;
import br.com.imobiliaria.domain.repository.LocacaoRepository;

@ExtendWith(MockitoExtension.class)
class ImovelServiceTest {

    @Mock
    private ImovelRepository imovelRepository;

    @Mock
    private LocacaoRepository locacaoRepository;

    @Mock
    private ImovelMapperAdapter imovelMapperAdapter;

    @InjectMocks
    private ImovelService imovelService;

    @Test
    void deveImpedirExclusaoDeImovelComLocacoesAtivasOuFuturas() {
        Imovel imovel = new Imovel(1, "Casa", "Rua A", "12345-000", 2, 1, 0, 80, BigDecimal.valueOf(100), null);
        when(imovelRepository.findById(1)).thenReturn(Optional.of(imovel));
        when(locacaoRepository.findAtivasOuFuturasPorImovel(eq(1), eq(StatusLocacao.ATIVO), any(LocalDate.class)))
                .thenReturn(List.of(new Locacao()));

        assertThrows(ImovelPossuiLocacoesException.class, () -> imovelService.excluir(1));
        verify(imovelRepository, never()).delete(any());
    }

    @Test
    void devePermitirExclusaoDeImovelSemLocacoesAtivasOuFuturas() {
        Imovel imovel = new Imovel(1, "Casa", "Rua A", "12345-000", 2, 1, 0, 80, BigDecimal.valueOf(100), null);
        when(imovelRepository.findById(1)).thenReturn(Optional.of(imovel));
        when(locacaoRepository.findAtivasOuFuturasPorImovel(eq(1), eq(StatusLocacao.ATIVO), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> imovelService.excluir(1));
        verify(imovelRepository).delete(imovel);
    }

    @Test
    void devePesquisarImoveisComQueryByExample() {
        ImovelFiltroRequest filtro = new ImovelFiltroRequest(
                "apartamento",
                null,
                null,
                2,
                null,
                null,
                null,
                null,
                null
        );

        Imovel probe = new Imovel();
        probe.setTipoImovel("apartamento");
        probe.setDormitorios(2);

        Imovel imovelEncontrado = new Imovel(1, "Apartamento", "Rua das Flores", "12345-000", 2, 1, 0, 60, BigDecimal.valueOf(1500), null);
        ImovelResponse responseDto = new ImovelResponse(
                1, "Apartamento", "Rua das Flores", "12345-000", 2, 1, 0, 60, BigDecimal.valueOf(1500), null
        );

        when(imovelMapperAdapter.toEntity(filtro)).thenReturn(probe);
        when(imovelRepository.findAll(org.mockito.ArgumentMatchers.<Example<Imovel>>any()))
            .thenReturn(List.of(imovelEncontrado));
        when(imovelMapperAdapter.toResponseList(List.of(imovelEncontrado))).thenReturn(List.of(responseDto));

        List<ImovelResponse> resultado = imovelService.pesquisar(filtro);

        org.junit.jupiter.api.Assertions.assertNotNull(resultado);
        org.junit.jupiter.api.Assertions.assertEquals(1, resultado.size());
        org.junit.jupiter.api.Assertions.assertEquals("Apartamento", resultado.get(0).tipoImovel());
        verify(imovelRepository).findAll(org.mockito.ArgumentMatchers.<Example<Imovel>>any());
    }
}
