package br.com.imobiliaria.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.imobiliaria.api.dto.request.ClienteRequest;
import br.com.imobiliaria.api.dto.request.UsuarioCadastroPublicoRequest;
import br.com.imobiliaria.domain.model.Cliente;
import br.com.imobiliaria.domain.model.Perfil;
import br.com.imobiliaria.domain.model.Usuario;
import br.com.imobiliaria.domain.repository.ClienteRepository;
import br.com.imobiliaria.domain.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PerfilService perfilService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void cadastroPublicoCriaClienteEVinculaAoUsuario() {
        ClienteRequest dadosCliente = new ClienteRequest(
                "Maria Silva", "12345678901", "11999999999", "maria@example.com", LocalDate.of(1990, 1, 1));
        UsuarioCadastroPublicoRequest request = new UsuarioCadastroPublicoRequest("maria", "senha", dadosCliente);
        Perfil perfilCliente = new Perfil();
        perfilCliente.setNome("CLIENTE");

        when(usuarioRepository.existsByLogin("maria")).thenReturn(false);
        when(passwordEncoder.encode("senha")).thenReturn("senha-criptografada");
        when(perfilService.buscarOuCriar("CLIENTE")).thenReturn(perfilCliente);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente cliente = invocation.getArgument(0);
            cliente.setId(42);
            return cliente;
        });
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = usuarioService.cadastrarPublico(request);

        assertEquals(42, response.clienteId());
        verify(clienteRepository).save(any(Cliente.class));
        verify(usuarioRepository).save(any(Usuario.class));
    }
}