package br.com.imobiliaria.api.domain.service;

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

import br.com.imobiliaria.api.domain.exception.ImovelPossuiLocacoesException;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.repository.ImovelRepository;
import br.com.imobiliaria.api.domain.repository.LocacaoRepository;
import br.com.imobiliaria.api.domain.service.conversoes.ImovelConversaoService;

@ExtendWith(MockitoExtension.class)
class ImovelServiceTest {

    @Mock
    private ImovelRepository imovelRepository;

    @Mock
    private LocacaoRepository locacaoRepository;

    @Mock
    private ImovelConversaoService imovelConversaoService;

    @InjectMocks
    private ImovelService imovelService;

    @Test
    void deveImpedirExclusaoDeImovelComLocacoesAtivasOuFuturas() {
        Imovel imovel = new Imovel(1, "Casa", "Rua A", "12345-000", 2, 1, 0, 80, BigDecimal.valueOf(100), null);
        when(imovelRepository.findById(1)).thenReturn(Optional.of(imovel));
        when(locacaoRepository.findAtivasOuFuturasPorImovel(eq(1), any(LocalDate.class)))
                .thenReturn(List.of(new Locacao()));

        assertThrows(ImovelPossuiLocacoesException.class, () -> imovelService.excluir(1));
        verify(imovelRepository, never()).delete(any());
    }

    @Test
    void devePermitirExclusaoDeImovelSemLocacoesAtivasOuFuturas() {
        Imovel imovel = new Imovel(1, "Casa", "Rua A", "12345-000", 2, 1, 0, 80, BigDecimal.valueOf(100), null);
        when(imovelRepository.findById(1)).thenReturn(Optional.of(imovel));
        when(locacaoRepository.findAtivasOuFuturasPorImovel(eq(1), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> imovelService.excluir(1));
        verify(imovelRepository).delete(imovel);
    }
}
