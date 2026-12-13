package br.com.imobiliaria.security.authentication;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import br.com.imobiliaria.domain.model.Usuario;

public class UsuarioSistema implements UserDetails {

    private final Usuario usuario;
    private final Set<GrantedAuthority> authorities;

    public UsuarioSistema(Usuario usuario) {
        this.usuario = usuario;
        this.authorities = usuario.getPerfis().stream()
                .map(perfil -> {
                    String nome = perfil.getNome().toUpperCase();
                    if (!nome.startsWith("ROLE_")) {
                        nome = "ROLE_" + nome;
                    }
                    return new SimpleGrantedAuthority(nome);
                })
                .collect(Collectors.toSet());
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Integer getUsuarioId() {
        return usuario.getId();
    }

    public Integer getClienteId() {
        return usuario.getCliente() != null ? usuario.getCliente().getId() : null;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return usuario.getSenha();
    }

    @Override
    public String getUsername() {
        return usuario.getLogin();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

