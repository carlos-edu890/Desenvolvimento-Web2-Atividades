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

import br.com.imobiliaria.api.api.dto.ImovelDTO;
import br.com.imobiliaria.api.domain.model.Imovel;
import br.com.imobiliaria.api.domain.service.ImovelService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/imoveis")
public class ControllerImovel {

    private final ImovelService imovelService;

    public ControllerImovel(ImovelService imovelService) {
        this.imovelService = imovelService;
    }

    @GetMapping
    public ResponseEntity<List<Imovel>> listar() {
        return ResponseEntity.ok(imovelService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Imovel> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(imovelService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Imovel> criar(@Valid @RequestBody ImovelDTO imovelDTO) {
        Imovel imovel = imovelService.salvar(imovelDTO);
        return ResponseEntity.created(URI.create("/imoveis/" + imovel.getId())).body(imovel);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Imovel> atualizar(@PathVariable Integer id, @Valid @RequestBody ImovelDTO imovelDTO) {
        
        if (!imovelService.existeId(id)) {
            return ResponseEntity.notFound().build();
        }
        
        Imovel imovel = imovelService.atualizar(id, imovelDTO);
        return ResponseEntity.ok(imovel);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        imovelService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
