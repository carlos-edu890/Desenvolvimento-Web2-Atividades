package br.com.imobiliaria.security.authorization;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import br.com.imobiliaria.security.authentication.UsuarioSistema;
import br.com.imobiliaria.domain.model.Locacao;
import br.com.imobiliaria.domain.repository.LocacaoRepository;
import br.com.imobiliaria.domain.repository.UsuarioRepository;

@Component("securityService")
public class SecurityService {

    private final LocacaoRepository locacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public SecurityService(LocacaoRepository locacaoRepository, UsuarioRepository usuarioRepository) {
        this.locacaoRepository = locacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioSistema getUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioSistema usuarioSistema) {
            return usuarioSistema;
        }
        return null;
    }

    public Integer getClienteIdAutenticado() {
        UsuarioSistema usuario = getUsuarioAutenticado();
        return usuario != null ? usuario.getClienteId() : null;
    }

    public boolean isClienteAutenticado(String cpf) {
        UsuarioSistema usuario = getUsuarioAutenticado();
        if (usuario == null || cpf == null || usuario.getUsuarioId() == null) {
            return false;
        }
        return usuarioRepository.existsByIdAndCliente_Cpf(usuario.getUsuarioId(), cpf);
    }

    public boolean podeConsultarLocacao(Integer locacaoId) {
        UsuarioSistema usuario = getUsuarioAutenticado();
        if (usuario == null) {
            return false;
        }
        boolean hasAdminOrAtendente = usuario.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ATENDENTE"));
        if (hasAdminOrAtendente) {
            return true;
        }

        Integer clienteId = usuario.getClienteId();
        if (clienteId == null) {
            return false;
        }

        Locacao locacao = locacaoRepository.findById(locacaoId).orElse(null);
        if (locacao == null || locacao.getInquilino() == null) {
            return false;
        }
        return clienteId.equals(locacao.getInquilino().getId());
    }
}

