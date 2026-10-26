package br.com.imobiliaria.api.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import br.com.imobiliaria.api.dto.request.AluguelRequest;
import br.com.imobiliaria.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.domain.model.StatusLocacao;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class DtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void configurarValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void fecharValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void aceitaClienteComDadosValidosERejeitaCpfInvalido() {
        ClienteRequest valido = new ClienteRequest("Maria Silva", "12345678901", "11999999999",
                "maria@example.com", LocalDate.now().minusYears(25));
        ClienteRequest invalido = new ClienteRequest("Maria Silva", "123", "11999999999",
                "maria@example.com", LocalDate.now().minusYears(25));

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }

    @Test
    void aceitaClienteRequestComDadosValidosERejeitaCpfInvalido() {
        ClienteRequest valido = new ClienteRequest("Maria Silva", "12345678901", "11999999999",
                "maria@example.com", LocalDate.now().minusYears(25));
        ClienteRequest invalido = new ClienteRequest("Maria Silva", "123", "11999999999",
                "maria@example.com", LocalDate.now().minusYears(25));

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }

    @Test
    void exigeDadosEValoresValidosParaImovel() {
        ImovelRequest valido = new ImovelRequest("Apartamento", "Rua Central, 10", "12345-678",
                2, 1, 1, 80, BigDecimal.valueOf(1800), null);
        ImovelRequest invalido = new ImovelRequest("", "Rua Central, 10", "12345-678",
                2, 1, 1, 0, BigDecimal.valueOf(-1), null);

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }

    @Test
    void exigeDadosEValoresValidosParaImovelRequest() {
        ImovelRequest valido = new ImovelRequest("Apartamento", "Rua Central, 10", "12345-678",
                2, 1, 1, 80, BigDecimal.valueOf(1800), null);
        ImovelRequest invalido = new ImovelRequest("", "Rua Central, 10", "12345-678",
                2, 1, 1, 0, BigDecimal.valueOf(-1), null);

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }

    @Test
    void validaPeriodoDaLocacao() {
        LocalDate hoje = LocalDate.now();
        ImovelRequest imovel = new ImovelRequest("Apartamento", "Rua Central, 10", "12345-678",
                2, 1, 1, 80, BigDecimal.valueOf(1800), null);
        ClienteRequest cliente = new ClienteRequest("Maria Silva", "12345678901", "11999999999",
                "maria@example.com", hoje.minusYears(25));

        LocacaoRequest valida = new LocacaoRequest(imovel, cliente, StatusLocacao.ATIVO, hoje.plusDays(5),
                hoje.plusDays(1), 10, BigDecimal.ZERO, null);
        LocacaoRequest invalida = new LocacaoRequest(imovel, cliente, StatusLocacao.ATIVO, hoje.plusDays(1),
                hoje.plusDays(5), 10, BigDecimal.ZERO, null);
        LocacaoRequest datasIguais = new LocacaoRequest(imovel, cliente, StatusLocacao.ATIVO, hoje.plusDays(1),
                hoje.plusDays(1), 10, BigDecimal.ZERO, null);

        assertTrue(validator.validate(valida).isEmpty());
        assertTrue(validator.validate(invalida).stream()
                .anyMatch(violacao -> violacao.getPropertyPath().toString().equals("periodoValido")));
        assertTrue(validator.validate(datasIguais).stream()
                .anyMatch(violacao -> violacao.getPropertyPath().toString().equals("periodoValido")));
    }

    @Test
    void validaPeriodoDaLocacaoRequest() {
        LocalDate hoje = LocalDate.now();
        ImovelRequest imovel = new ImovelRequest("Apartamento", "Rua Central, 10", "12345-678",
                2, 1, 1, 80, BigDecimal.valueOf(1800), null);
        ClienteRequest cliente = new ClienteRequest("Maria Silva", "12345678901", "11999999999",
                "maria@example.com", hoje.minusYears(25));

        LocacaoRequest valida = new LocacaoRequest(imovel, cliente, StatusLocacao.ATIVO, hoje.plusDays(5),
                hoje.plusDays(1), 10, BigDecimal.ZERO, null);
        LocacaoRequest invalida = new LocacaoRequest(imovel, cliente, StatusLocacao.ATIVO, hoje.plusDays(1),
                hoje.plusDays(5), 10, BigDecimal.ZERO, null);

        assertTrue(validator.validate(valida).isEmpty());
        assertTrue(validator.validate(invalida).stream()
                .anyMatch(violacao -> violacao.getPropertyPath().toString().equals("periodoValido")));
    }

    @Test
    void validaAluguelRequest() {
        AluguelRequest valido = new AluguelRequest(1, LocalDate.now().plusMonths(1), BigDecimal.valueOf(1500), "Pago via PIX");
        AluguelRequest invalido = new AluguelRequest(null, null, BigDecimal.valueOf(-10), null);

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }
}
