package br.com.imobiliaria.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.imobiliaria.api.dto.response.PerfilResponse;
import br.com.imobiliaria.domain.service.PerfilService;

@RestController
@RequestMapping("/perfis")
public class ControllerPerfil {

    private final PerfilService perfilService;

    public ControllerPerfil(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public ResponseEntity<List<PerfilResponse>> listar() {
        return ResponseEntity.ok(perfilService.listar());
    }
}

