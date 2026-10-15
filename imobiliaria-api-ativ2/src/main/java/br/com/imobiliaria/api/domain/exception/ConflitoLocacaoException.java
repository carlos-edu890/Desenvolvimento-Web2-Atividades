package br.com.imobiliaria.api.domain.exception;

public class ConflitoLocacaoException extends RuntimeException {

    public ConflitoLocacaoException(String mensagem) {
        super(mensagem);
    }
}
