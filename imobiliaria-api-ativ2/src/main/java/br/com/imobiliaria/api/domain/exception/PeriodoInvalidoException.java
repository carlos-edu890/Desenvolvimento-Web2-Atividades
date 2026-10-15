package br.com.imobiliaria.api.domain.exception;

public class PeriodoInvalidoException extends RuntimeException {

    public PeriodoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
