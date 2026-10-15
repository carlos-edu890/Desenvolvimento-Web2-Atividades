package br.com.imobiliaria.api.api.controlleradvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.com.imobiliaria.api.api.dto.response.ProblemaResponse;
import br.com.imobiliaria.api.domain.exception.ConflitoLocacaoException;
import br.com.imobiliaria.api.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.api.domain.exception.ImovelPossuiLocacoesException;
import br.com.imobiliaria.api.domain.exception.PeriodoInvalidoException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<ProblemaResponse> naoEncontrado(EntidadeNaoEncontradaException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(ConflitoLocacaoException.class)
    public ResponseEntity<ProblemaResponse> conflitoLocacao(ConflitoLocacaoException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("periodo", e.getMessage());
        return resposta(HttpStatus.CONFLICT, e.getMessage(), campos);
    }

    @ExceptionHandler(ImovelPossuiLocacoesException.class)
    public ResponseEntity<ProblemaResponse> imovelPossuiLocacoes(ImovelPossuiLocacoesException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("imovel", e.getMessage());
        return resposta(HttpStatus.CONFLICT, e.getMessage(), campos);
    }

    @ExceptionHandler(PeriodoInvalidoException.class)
    public ResponseEntity<ProblemaResponse> periodoInvalido(PeriodoInvalidoException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("periodo", e.getMessage());
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage(), campos);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemaResponse> negocio(IllegalArgumentException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        String campo = identificarCampo(e.getMessage());
        campos.put(campo, e.getMessage());

        return resposta(HttpStatus.BAD_REQUEST, e.getMessage(), campos);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemaResponse> validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();

        e.getBindingResult().getFieldErrors().forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
        e.getBindingResult().getGlobalErrors().forEach(error ->
                campos.put(error.getObjectName(), error.getDefaultMessage()));

        return resposta(HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos.", campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemaResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        String detalhe = "O JSON enviado possui erros de sintaxe ou tipos de dados incompatíveis.";

        campos.put("json", "Erro de sintaxe no JSON: " + e.getMessage());

        return resposta(HttpStatus.BAD_REQUEST, detalhe, campos);
    }

    private ResponseEntity<ProblemaResponse> resposta(HttpStatus status, String detalhe, Map<String, String> campos) {
        return ResponseEntity.status(status).body(new ProblemaResponse(OffsetDateTime.now(), status.value(), status.getReasonPhrase(), detalhe, campos));
    }

    private String identificarCampo(String mensagem) {
        String mensagemNormalizada = mensagem == null ? "" : mensagem.toLowerCase(Locale.ROOT);

        if (mensagemNormalizada.contains("imóvel") || mensagemNormalizada.contains("imovel")) {
            return "imovel";
        }
        if (mensagemNormalizada.contains("inquilino")) {
            return "inquilino";
        }

        return "argumento";
    }
}
