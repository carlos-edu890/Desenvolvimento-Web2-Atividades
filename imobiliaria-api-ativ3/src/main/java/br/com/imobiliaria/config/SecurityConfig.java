package br.com.imobiliaria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import br.com.imobiliaria.security.authentication.CustomAuthenticationEntryPoint;
import br.com.imobiliaria.security.authorization.CustomAccessDeniedHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(CustomAuthenticationEntryPoint authenticationEntryPoint,
                          CustomAccessDeniedHandler accessDeniedHandler) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos (cadastro público e h2 console se necessário)
                .requestMatchers(HttpMethod.POST, "/usuarios/cadastrar").permitAll()
                .requestMatchers("/h2-console/**").permitAll()

                // Gerenciar usuários e perfis -> Apenas ADMIN
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/perfis/**").hasRole("ADMIN")

                // Consultar imóveis -> ADMIN, ATENDENTE, CLIENTE
                .requestMatchers(HttpMethod.GET, "/imoveis/**").hasAnyRole("ADMIN", "ATENDENTE", "CLIENTE")
                // Cadastrar, atualizar e excluir imóveis -> ADMIN, ATENDENTE
                .requestMatchers(HttpMethod.POST, "/imoveis/**").hasAnyRole("ADMIN", "ATENDENTE")
                .requestMatchers(HttpMethod.PUT, "/imoveis/**").hasAnyRole("ADMIN", "ATENDENTE")
                .requestMatchers(HttpMethod.DELETE, "/imoveis/**").hasAnyRole("ADMIN", "ATENDENTE")

                // Cadastrar, atualizar, listar clientes -> ADMIN, ATENDENTE
                .requestMatchers("/clientes/**").hasAnyRole("ADMIN", "ATENDENTE")

                // Locações: métodos são controlados com segurança adicional ou método security
                .requestMatchers(HttpMethod.GET, "/locacoes/**").hasAnyRole("ADMIN", "ATENDENTE", "CLIENTE")
                .requestMatchers(HttpMethod.POST, "/locacoes/**").hasAnyRole("ADMIN", "ATENDENTE", "CLIENTE")
                .requestMatchers(HttpMethod.PUT, "/locacoes/**").hasAnyRole("ADMIN", "ATENDENTE")
                .requestMatchers(HttpMethod.DELETE, "/locacoes/**").hasAnyRole("ADMIN", "ATENDENTE")

                // Qualquer outra requisição requer autenticação
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}

