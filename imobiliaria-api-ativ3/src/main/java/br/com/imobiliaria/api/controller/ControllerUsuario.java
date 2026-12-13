package br.com.imobiliaria.api.controller;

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

import br.com.imobiliaria.api.dto.request.AtualizarPerfisRequest;
import br.com.imobiliaria.api.dto.request.UsuarioAdminRequest;
import br.com.imobiliaria.api.dto.request.UsuarioCadastroPublicoRequest;
import br.com.imobiliaria.api.dto.response.UsuarioResponse;
import br.com.imobiliaria.domain.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class ControllerUsuario {

    private final UsuarioService usuarioService;

    public ControllerUsuario(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<UsuarioResponse> cadastrarPublico(@Valid @RequestBody UsuarioCadastroPublicoRequest request) {
        UsuarioResponse response = usuarioService.cadastrarPublico(request);
        return ResponseEntity.created(URI.create("/usuarios/" + response.id())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioAdminRequest request) {
        UsuarioResponse response = usuarioService.cadastrarAdmin(request);
        return ResponseEntity.created(URI.create("/usuarios/" + response.id())).body(response);
    }

    @PutMapping("/{id}/perfis")
    public ResponseEntity<UsuarioResponse> atualizarPerfis(@PathVariable Integer id,
                                                           @Valid @RequestBody AtualizarPerfisRequest request) {
        UsuarioResponse response = usuarioService.atualizarPerfis(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

