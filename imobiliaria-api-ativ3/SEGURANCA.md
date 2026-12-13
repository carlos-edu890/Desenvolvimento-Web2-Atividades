# Segurança da API

Este documento descreve como a autenticação e a autorização estão organizadas neste projeto, incluindo as classes de segurança e os modelos `Usuario` e `Perfil`.

## Visão geral

A API usa Spring Security com autenticação HTTP Basic. Cada requisição protegida envia login e senha; o Spring procura o usuário no banco, verifica a senha usando BCrypt e aplica as regras de acesso associadas aos perfis do usuário.

A aplicação não mantém sessão HTTP entre requisições (`STATELESS`). A configuração de segurança fica em `src/main/java/br/com/imobiliaria/config/SecurityConfig.java`.

## Classes de configuração e autenticação

### `SecurityConfig`

Configura o filtro de segurança, o codificador de senhas e as regras de acesso.

- `passwordEncoder()`: cria um `BCryptPasswordEncoder`, usado para gerar e comparar hashes de senha.
- `securityFilterChain(HttpSecurity http)`: configura:
  - HTTP Basic;
  - aplicação sem estado e CSRF desabilitado;
  - `CustomAuthenticationEntryPoint` para falhas de autenticação;
  - `CustomAccessDeniedHandler` para usuários autenticados sem permissão;
  - restrições por rota, método HTTP e perfil.

Regras principais configuradas:

| Recurso | Acesso |
| --- | --- |
| `POST /usuarios/cadastrar` | Público; cria usuário com perfil `CLIENTE` |
| `/usuarios/**` e `/perfis/**` | `ADMIN` |
| `GET /imoveis/**` | `ADMIN`, `ATENDENTE` ou `CLIENTE` |
| `POST`, `PUT` e `DELETE /imoveis/**` | `ADMIN` ou `ATENDENTE` |
| `/clientes/**` | `ADMIN` ou `ATENDENTE` |
| `GET` e `POST /locacoes/**` | Regras gerais permitem os três perfis; há verificações específicas adicionais no controller |
| `PUT` e `DELETE /locacoes/**` | `ADMIN` ou `ATENDENTE` |
| Demais requisições | Exigem autenticação |

As anotações `@PreAuthorize` em `ControllerLocacao` complementam essas regras. Por exemplo, um cliente só pode criar locação para o CPF vinculado à própria conta e consultar uma locação que lhe pertença.

### `CustomUserDetailsService`

Implementa o mecanismo do Spring Security para localizar usuários durante a autenticação.

- `loadUserByUsername(String username)`: busca o registro pelo login usando `UsuarioRepository`. Se não encontrar, lança `UsernameNotFoundException`; se encontrar, cria um `UsuarioSistema` para o Spring usar durante a requisição.

### `UsuarioSistema`

Adapta o modelo de domínio `Usuario` à interface `UserDetails`, que é o formato esperado pelo Spring Security.

- O construtor converte os perfis em authorities. Por exemplo, `ADMIN` vira `ROLE_ADMIN`.
- `getUsername()` e `getPassword()` fornecem login e hash da senha para o processo de autenticação.
- `getAuthorities()` fornece os papéis do usuário para as regras de autorização.
- `getUsuario()`, `getUsuarioId()` e `getClienteId()` disponibilizam o modelo e seus identificadores para a aplicação.
- `isAccountNonExpired()`, `isAccountNonLocked()`, `isCredentialsNonExpired()` e `isEnabled()` retornam `true`; não há, atualmente, regras de expiração, bloqueio ou desativação implementadas nessa classe.

### `CustomAuthenticationEntryPoint`

Implementa `AuthenticationEntryPoint` e personaliza a resposta quando falta autenticação ou as credenciais são inválidas.

- `commence(...)`: envia status `401 Unauthorized`, conteúdo JSON e o header `WWW-Authenticate`. O corpo é um `ProblemaResponse` com horário, status e mensagem de falha.
- Os construtores configuram um `ObjectMapper` com suporte a `OffsetDateTime`; o construtor que recebe um mapper permite reutilizar a configuração fornecida.

### `CustomAccessDeniedHandler`

Implementa `AccessDeniedHandler` e personaliza a resposta quando o usuário foi autenticado, mas não tem autorização para a operação.

- `handle(...)`: envia status `403 Forbidden` e um `ProblemaResponse` em JSON.
- Seus construtores configuram o `ObjectMapper` para serializar corretamente datas Java Time.

Em resumo: `401` indica problema de autenticação; `403` indica que a identidade foi reconhecida, mas não tem a permissão necessária.

## Classes de autorização

### `SecurityService`

É um componente chamado pelas expressões `@PreAuthorize`, identificado pelo nome `securityService`.

- `getUsuarioAutenticado()`: obtém o principal atual do `SecurityContextHolder` e o retorna como `UsuarioSistema`, se disponível.
- `getClienteIdAutenticado()`: retorna o ID do cliente associado ao principal, quando há usuário autenticado.
- `isClienteAutenticado(String cpf)`: verifica por consulta ao `UsuarioRepository` se o ID do usuário autenticado está associado ao CPF informado. Isso evita acessar diretamente a relação `Cliente`, que é carregada como `LAZY`.
- `podeConsultarLocacao(Integer locacaoId)`: permite a consulta a `ADMIN` e `ATENDENTE`; para os demais usuários, verifica se a locação pertence ao cliente associado ao usuário.

### `DatabaseInitializer`

Implementa `CommandLineRunner` e prepara alguns dados de segurança na inicialização.

- `run(String... args)`: garante que existam os perfis `ADMIN`, `ATENDENTE` e `CLIENTE`; cria, caso ainda não existam, usuários de demonstração para esses perfis. As senhas são codificadas com o `PasswordEncoder`.
- Se existir um cliente cadastrado, o usuário de demonstração `cliente` é associado ao primeiro cliente encontrado.

As credenciais definidas nessa classe são apenas para desenvolvimento/demonstração. Não devem ser mantidas como credenciais de produção.

## Modelos de domínio

### `Usuario`

Representa uma conta na tabela `usuarios`.

- `id`: identificador gerado pelo banco.
- `login`: obrigatório e único.
- `senha`: obrigatório; a aplicação deve armazenar o hash produzido pelo `PasswordEncoder`, não a senha em texto puro.
- `perfis`: relação muitos-para-muitos com `Perfil`, armazenada pela tabela de associação `usuario_perfis` e carregada com `EAGER`.
- `cliente`: relação muitos-para-um opcional com `Cliente`, carregada com `LAZY`. Permite associar uma conta de usuário ao cadastro de cliente correspondente.

### `Perfil`

Representa um papel de acesso na tabela `perfis`.

- `id`: identificador gerado pelo banco.
- `nome`: obrigatório, único e limitado a 50 caracteres; exemplos usados pela aplicação são `ADMIN`, `ATENDENTE` e `CLIENTE`.
- `Perfil(String nome)`: construtor conveniente para criar um perfil a partir do nome.

Um perfil não é uma conta. Ele descreve as permissões atribuídas a uma conta por meio da associação `Usuario.perfis`. O Spring recebe esses nomes como authorities `ROLE_ADMIN`, `ROLE_ATENDENTE` e `ROLE_CLIENTE`.

## Fluxo resumido de uma requisição protegida

1. O cliente HTTP envia a requisição com HTTP Basic.
2. `CustomUserDetailsService` procura o usuário pelo login.
3. `UsuarioSistema` fornece a senha codificada e as authorities do usuário ao Spring Security.
4. O `PasswordEncoder` verifica a senha; as regras de `SecurityConfig` e eventuais `@PreAuthorize` decidem se a requisição é permitida.
5. Se a autenticação falhar, `CustomAuthenticationEntryPoint` responde `401`; se a autorização falhar, `CustomAccessDeniedHandler` responde `403`.
6. Se autorizada, a requisição segue para o controller e os serviços da aplicação.
