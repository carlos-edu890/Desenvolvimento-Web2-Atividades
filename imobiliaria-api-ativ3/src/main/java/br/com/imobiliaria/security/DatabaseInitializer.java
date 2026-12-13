package br.com.imobiliaria.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.com.imobiliaria.domain.model.Cliente;
import br.com.imobiliaria.domain.model.Perfil;
import br.com.imobiliaria.domain.model.Usuario;
import br.com.imobiliaria.domain.repository.ClienteRepository;
import br.com.imobiliaria.domain.repository.PerfilRepository;
import br.com.imobiliaria.domain.repository.UsuarioRepository;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseInitializer(UsuarioRepository usuarioRepository,
                               PerfilRepository perfilRepository,
                               ClienteRepository clienteRepository,
                               PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Perfil roleAdmin = perfilRepository.findByNome("ADMIN")
                .orElseGet(() -> perfilRepository.save(new Perfil("ADMIN")));
        Perfil roleAtendente = perfilRepository.findByNome("ATENDENTE")
                .orElseGet(() -> perfilRepository.save(new Perfil("ATENDENTE")));
        Perfil roleCliente = perfilRepository.findByNome("CLIENTE")
                .orElseGet(() -> perfilRepository.save(new Perfil("CLIENTE")));

        if (usuarioRepository.findByLogin("admin").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setLogin("admin");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.getPerfis().add(roleAdmin);
            usuarioRepository.save(admin);
        }

        if (usuarioRepository.findByLogin("atendente").isEmpty()) {
            Usuario atendente = new Usuario();
            atendente.setLogin("atendente");
            atendente.setSenha(passwordEncoder.encode("atendente123"));
            atendente.getPerfis().add(roleAtendente);
            usuarioRepository.save(atendente);
        }

        if (usuarioRepository.findByLogin("cliente").isEmpty()) {
            Usuario clienteUser = new Usuario();
            clienteUser.setLogin("cliente");
            clienteUser.setSenha(passwordEncoder.encode("cliente123"));
            clienteUser.getPerfis().add(roleCliente);

            // Vincula ao primeiro cliente existente caso haja algum cadastrado
            clienteRepository.findAll().stream().findFirst().ifPresent(clienteUser::setCliente);

            usuarioRepository.save(clienteUser);
        }
    }
}

