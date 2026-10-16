package br.com.imobiliaria.api.api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.imobiliaria.api.api.dto.request.ImovelFiltroRequest;
import br.com.imobiliaria.api.api.dto.request.ImovelRequest;
import br.com.imobiliaria.api.api.dto.response.ImovelResponse;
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
    public ResponseEntity<List<ImovelResponse>> listar() {
        return ResponseEntity.ok(imovelService.listar());
    }

    @GetMapping("/pesquisa")
    public ResponseEntity<List<ImovelResponse>> pesquisar(ImovelFiltroRequest filtro) {
        return ResponseEntity.ok(imovelService.pesquisar(filtro));
    }

    @GetMapping("/paginado")
    public ResponseEntity<List<ImovelResponse>> listarPaginado(@RequestParam(defaultValue = "0") int numPagina, @RequestParam(defaultValue = "4") int tamanhoPagina) {
        if (numPagina < 0 || tamanhoPagina <= 0) {
            return ResponseEntity.badRequest().build();
        }

        if (tamanhoPagina > 10) {
            tamanhoPagina = 10;
        }

        PageRequest pageRequest = PageRequest.of(numPagina, tamanhoPagina);

        return ResponseEntity.ok(imovelService.paginacao(pageRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImovelResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(imovelService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ImovelResponse> criar(@Valid @RequestBody ImovelRequest imovelRequest) {
        ImovelResponse imovel = imovelService.salvar(imovelRequest);
        return ResponseEntity.created(URI.create("/imoveis/" + imovel.getId())).body(imovel);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ImovelResponse> atualizar(@PathVariable Integer id, @Valid @RequestBody ImovelRequest imovelRequest) {
        if (!imovelService.existeId(id)) {
            return ResponseEntity.notFound().build();
        }
        
        ImovelResponse imovel = imovelService.atualizar(id, imovelRequest);
        return ResponseEntity.ok(imovel);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        imovelService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
