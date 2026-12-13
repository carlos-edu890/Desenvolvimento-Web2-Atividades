package br.com.imobiliaria.api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.imobiliaria.api.dto.request.LocacaoRequest;
import br.com.imobiliaria.api.dto.response.LocacaoResponse;
import br.com.imobiliaria.security.authentication.UsuarioSistema;
import br.com.imobiliaria.domain.service.LocacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/locacoes")
public class ControllerLocacao {

    private final LocacaoService locacaoService;

    public ControllerLocacao(LocacaoService locacaoService) {
        this.locacaoService = locacaoService;
    }

    @GetMapping
    public ResponseEntity<List<LocacaoResponse>> listar(@AuthenticationPrincipal UsuarioSistema usuario) {
        // Se for CLIENTE, consulta apenas as próprias locações
        boolean isApenasCliente = usuario.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ATENDENTE"));

        if (isApenasCliente) {
            Integer clienteId = usuario.getClienteId();
            if (clienteId == null) {
                return ResponseEntity.ok(List.of());
            }
            return ResponseEntity.ok(locacaoService.listarPorCliente(clienteId));
        }

        // ADMIN e ATENDENTE podem consultar todas as locações
        return ResponseEntity.ok(locacaoService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@securityService.podeConsultarLocacao(#id)")
    public ResponseEntity<LocacaoResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(locacaoService.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE') or (hasRole('CLIENTE') and @securityService.isClienteAutenticado(#locacaoRequest.inquilino().cpf()))")
    public ResponseEntity<LocacaoResponse> criar(@Valid @RequestBody LocacaoRequest locacaoRequest) {
        LocacaoResponse locacao = locacaoService.salvar(locacaoRequest);
        return ResponseEntity.created(URI.create("/locacoes/" + locacao.id())).body(locacao);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<LocacaoResponse> atualizar(@PathVariable Integer id, @Valid @RequestBody LocacaoRequest locacaoRequest) {
        if (!locacaoService.existeId(id)) {
            return ResponseEntity.notFound().build();
        }
        
        LocacaoResponse locacao = locacaoService.atualizar(id, locacaoRequest);
        return ResponseEntity.ok(locacao);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        locacaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
