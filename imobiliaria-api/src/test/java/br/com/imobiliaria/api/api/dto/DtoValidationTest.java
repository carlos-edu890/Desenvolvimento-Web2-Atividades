package br.com.imobiliaria.api.api.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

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
        ClienteDTO valido = new ClienteDTO("Maria Silva", "12345678901", "11999999999",
                "maria@example.com", LocalDate.now().minusYears(25));
        ClienteDTO invalido = new ClienteDTO("Maria Silva", "123", "11999999999",
                "maria@example.com", LocalDate.now().minusYears(25));

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }

    @Test
    void exigeDadosEValoresValidosParaImovel() {
        ImovelDTO valido = new ImovelDTO("Apartamento", "Rua Central, 10", "12345-678",
                2, 1, 1, 80, BigDecimal.valueOf(1800), null);
        ImovelDTO invalido = new ImovelDTO("", "Rua Central, 10", "12345-678",
                2, 1, 1, 0, BigDecimal.valueOf(-1), null);

        assertTrue(validator.validate(valido).isEmpty());
        assertFalse(validator.validate(invalido).isEmpty());
    }

    @Test
    void validaPeriodoDaLocacao() {
        LocalDate hoje = LocalDate.now();
        ImovelDTO imovel = new ImovelDTO("Apartamento", "Rua Central, 10", "12345-678",
                2, 1, 1, 80, BigDecimal.valueOf(1800), null);
        ClienteDTO cliente = new ClienteDTO("Maria Silva", "12345678901", "11999999999",
                "maria@example.com", hoje.minusYears(25));

        LocacaoDTO valida = new LocacaoDTO(null, imovel, cliente, true, hoje.plusDays(5),
                hoje.plusDays(1), 10, BigDecimal.ZERO, BigDecimal.valueOf(1800), null);
        LocacaoDTO invalida = new LocacaoDTO(null, imovel, cliente, true, hoje.plusDays(1),
                hoje.plusDays(5), 10, BigDecimal.ZERO, BigDecimal.valueOf(1800), null);

        assertTrue(validator.validate(valida).isEmpty());
        assertTrue(validator.validate(invalida).stream()
                .anyMatch(violacao -> violacao.getPropertyPath().toString().equals("periodoValido")));
    }
}
