package br.com.imobiliaria.domain.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.imobiliaria.api.dto.request.AtualizarPerfisRequest;
import br.com.imobiliaria.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.dto.request.UsuarioAdminRequest;
import br.com.imobiliaria.api.dto.request.UsuarioCadastroPublicoRequest;
import br.com.imobiliaria.api.dto.response.UsuarioResponse;
import br.com.imobiliaria.domain.exception.EntidadeNaoEncontradaException;
import br.com.imobiliaria.domain.model.Cliente;
import br.com.imobiliaria.domain.model.Perfil;
import br.com.imobiliaria.domain.model.Usuario;
import br.com.imobiliaria.domain.repository.ClienteRepository;
import br.com.imobiliaria.domain.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PerfilService perfilService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          ClienteRepository clienteRepository,
                          PerfilService perfilService,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.perfilService = perfilService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UsuarioResponse buscarPorId(Integer id) {
        return toResponse(buscarEntidadePorId(id));
    }

    public Usuario buscarEntidadePorId(Integer id) {
        return usuarioRepository.findById(id).orElseThrow(() ->
                new EntidadeNaoEncontradaException("Usuário de id " + id + " não foi encontrado."));
    }

    public Usuario obterPorLogin(String login) {
        return usuarioRepository.findByLogin(login).orElse(null);
    }

    @Transactional
    public UsuarioResponse cadastrarAdmin(UsuarioAdminRequest request) {
        if (usuarioRepository.existsByLogin(request.login())) {
            throw new IllegalArgumentException("Já existe um usuário com o login: " + request.login());
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(request.login());
        usuario.setSenha(passwordEncoder.encode(request.senha()));

        Set<Perfil> perfis = new HashSet<>();
        if (request.perfis() != null && !request.perfis().isEmpty()) {
            for (String perfilNome : request.perfis()) {
                perfis.add(perfilService.buscarOuCriar(perfilNome));
            }
        } else {
            perfis.add(perfilService.buscarOuCriar("CLIENTE"));
        }
        usuario.setPerfis(perfis);

        if (request.clienteId() != null) {
            Cliente cliente = clienteRepository.findById(request.clienteId()).orElseThrow(() ->
                new EntidadeNaoEncontradaException("Cliente de id " + request.clienteId() + " não foi encontrado."));
            usuario.setCliente(cliente);
        }

        Usuario salvo = usuarioRepository.save(usuario);
        return toResponse(salvo);
    }

    @Transactional
    public UsuarioResponse cadastrarPublico(UsuarioCadastroPublicoRequest request) {
        if (usuarioRepository.existsByLogin(request.login())) {
            throw new IllegalArgumentException("Já existe um usuário com o login: " + request.login());
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(request.login());
        usuario.setSenha(passwordEncoder.encode(request.senha()));

        // Segurança: cadastro público SEMPRE recebe exclusivamente o perfil CLIENTE
        Perfil perfilCliente = perfilService.buscarOuCriar("CLIENTE");
        usuario.setPerfis(new HashSet<>(Set.of(perfilCliente)));

        ClienteRequest dadosCliente = request.cliente();
        Cliente cliente = new Cliente();
        cliente.setNomeCliente(dadosCliente.nomeCliente());
        cliente.setCpf(dadosCliente.cpf());
        cliente.setTelefone(dadosCliente.telefone());
        cliente.setEmail(dadosCliente.email());
        cliente.setDtNascimento(dadosCliente.dtNascimento());
        usuario.setCliente(clienteRepository.save(cliente));

        Usuario salvo = usuarioRepository.save(usuario);
        return toResponse(salvo);
    }

    @Transactional
    public UsuarioResponse atualizarPerfis(Integer id, AtualizarPerfisRequest request) {
        Usuario usuario = buscarEntidadePorId(id);
        Set<Perfil> perfis = new HashSet<>();
        for (String nomePerfil : request.perfis()) {
            perfis.add(perfilService.buscarOuCriar(nomePerfil));
        }
        usuario.setPerfis(perfis);
        Usuario salvo = usuarioRepository.save(usuario);
        return toResponse(salvo);
    }

    @Transactional
    public void excluir(Integer id) {
        Usuario usuario = buscarEntidadePorId(id);
        usuarioRepository.delete(usuario);
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        Set<String> nomesPerfis = usuario.getPerfis().stream()
                .map(Perfil::getNome)
                .collect(Collectors.toSet());
        Integer clienteId = usuario.getCliente() != null ? usuario.getCliente().getId() : null;
        return new UsuarioResponse(usuario.getId(), usuario.getLogin(), nomesPerfis, clienteId);
    }
}
