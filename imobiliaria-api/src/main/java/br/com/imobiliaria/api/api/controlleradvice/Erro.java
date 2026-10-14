package br.com.imobiliaria.api.api.controlleradvice;

public class Erro extends RuntimeException {

    public Erro(String message) {
        super(message);
    }
}