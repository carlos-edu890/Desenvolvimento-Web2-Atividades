package br.com.imobiliaria.domain.exception;

public class ConflitoLocacaoException extends RuntimeException {

    public ConflitoLocacaoException(String mensagem) {
        super(mensagem);
    }
}
