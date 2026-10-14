package br.com.imobiliaria.api.api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.imobiliaria.api.api.dto.LocacaoDTO;
import br.com.imobiliaria.api.domain.model.Locacao;
import br.com.imobiliaria.api.domain.service.LocacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/locacoes")
public class ControllerLocacao {

    private final LocacaoService locacaoService;

    public ControllerLocacao(LocacaoService locacaoService) {
        this.locacaoService = locacaoService;
    }

    @GetMapping
    public ResponseEntity<List<Locacao>> listar() {
        return ResponseEntity.ok(locacaoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Locacao> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(locacaoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Locacao> criar(@Valid @RequestBody LocacaoDTO locacaoDTO) {
        Locacao locacao = locacaoService.salvar(locacaoDTO);
        return ResponseEntity.created(URI.create("/locacoes/" + locacao.getId())).body(locacao);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Locacao> atualizar(@PathVariable Integer id, @Valid @RequestBody LocacaoDTO locacaoDTO) {
        
        if (!locacaoService.existeId(id)) {
            return ResponseEntity.notFound().build();
        }
        
        Locacao locacao = locacaoService.atualizar(id, locacaoDTO);
        return ResponseEntity.ok(locacao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        locacaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
