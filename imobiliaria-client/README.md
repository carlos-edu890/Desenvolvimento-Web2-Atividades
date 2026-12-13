# Documentação detalhada - imobiliaria-client

Este documento descreve o frontend da aplicação Imobiliária, desenvolvido com React, TypeScript e Vite. Ele explica a arquitetura, as rotas, a autenticação, os serviços HTTP, os componentes, as páginas, as regras de validação e a responsabilidade de cada arquivo importante do projeto.

## 1. Visão geral

O `imobiliaria-client` é uma interface web administrativa e operacional para:

- consultar, cadastrar, editar e excluir imóveis;
- consultar, cadastrar, editar e excluir clientes;
- consultar, cadastrar, editar e excluir locações;
- consultar o dashboard e seus indicadores;
- autenticar usuários;
- cadastrar contas públicas;
- administrar usuários e perfis;
- pesquisar e paginar imóveis.

O frontend usa autenticação HTTP Basic. A sessão não é persistida em `localStorage` nem em cookies pelo código atual. Durante a execução da aplicação, o usuário autenticado fica armazenado no `AuthContext`, enquanto o cabeçalho `Authorization: Basic ...` fica armazenado em uma variável do módulo HTTP e é incluído nas requisições.

Ao atualizar ou fechar o navegador, a autenticação em memória é perdida.

## 2. Tecnologias

- React 19
- React DOM 19
- TypeScript
- Vite 8
- React Router DOM 7
- Axios
- Tailwind CSS 4
- Lucide React
- Oxlint

## 3. Pré-requisitos

- Node.js compatível com Vite 8
- npm
- API Spring Boot executando em `http://localhost:8080`

## 4. Instalação e execução

Na pasta `imobiliaria-client`:

```bash
npm install
npm run dev
```

Por padrão, o Vite inicia o frontend em uma URL local exibida no terminal.

Para compilar:

```bash
npm run build
```

Para executar a versão compilada:

```bash
npm run preview
```

Para executar o lint:

```bash
npm run lint
```

## 5. Comunicação com a API

A URL base é definida em `src/api/client.ts`:

```text
VITE_API_URL, quando configurada
ou
/api, como valor padrão
```

Em desenvolvimento, `vite.config.ts` encaminha `/api/*` para `http://localhost:8080`, removendo o prefixo `/api`. Por exemplo:

```text
Frontend: /api/imoveis
API:      http://localhost:8080/imoveis
```

Uma variável opcional pode ser criada em um arquivo `.env`:

```env
VITE_API_URL=http://localhost:8080
```

Se `VITE_API_URL` estiver definida, o proxy pode não ser utilizado porque o frontend chamará diretamente essa URL.

## 6. Arquitetura

```text
main.tsx
  -> index.css
  -> App.tsx
       -> AuthProvider
       -> BrowserRouter
       -> ProtectedRoute
       -> Layout
            -> Página atual pelo Outlet

Páginas
  -> Serviços src/api/*
       -> apiClient Axios
            -> API Spring Boot

Páginas
  -> validators.ts
  -> types/index.ts
  -> componentes reutilizáveis
  -> AuthContext
```

## 7. Inicialização da aplicação

### `src/main.tsx`

Responsável pelo ponto de entrada do React.

- importa o estilo global de `src/index.css`;
- importa o componente principal `App`;
- cria a raiz React no elemento HTML `#root`;
- envolve a aplicação em `StrictMode`;
- monta o aplicativo no navegador.

`StrictMode` ajuda o desenvolvimento a detectar efeitos colaterais, mas pode executar determinados efeitos de desenvolvimento duas vezes.

### `src/App.tsx`

Responsável pelas rotas e pela estrutura geral.

Exporta:

- `App`: componente raiz das rotas;
- `default App`: exportação padrão para `main.tsx`.

Dentro de `App`:

- `AuthProvider` disponibiliza o contexto de autenticação;
- `BrowserRouter` habilita navegação pelo histórico do navegador;
- `Routes` associa URLs a componentes.

Rotas públicas:

| Rota | Componente | Acesso |
|---|---|---|
| `/login` | `LoginPage` | Público |
| `/register` | `RegisterPage` | Público |

Rotas protegidas dentro de `/`:

| Rota | Componente | Perfis |
|---|---|---|
| `/` | `DashboardPage` | Qualquer usuário autenticado |
| `/imoveis` | `ImoveisPage` | Qualquer usuário autenticado |
| `/clientes` | `ClientesPage` | `ADMIN` ou `ATENDENTE` |
| `/locacoes` | `LocacoesPage` | Qualquer usuário autenticado |
| `/usuarios` | `UsuariosPage` | `ADMIN` |

Qualquer caminho desconhecido redireciona para `/`.

## 8. Autenticação e autorização

### `src/context/AuthContext.tsx`

Implementa o contexto global de autenticação.

Interfaces internas:

- `AuthContextValue`
  - `user`: usuário autenticado ou `null`;
  - `login`: autentica com login e senha;
  - `logout`: limpa o usuário e o cabeçalho Basic;
  - `hasRole`: verifica se o usuário possui ao menos um dos perfis informados.

Funções exportadas:

- `AuthProvider({ children })`
  - cria o estado `user`;
  - chama `authenticateWithBasic` no login;
  - salva o usuário autenticado no contexto;
  - limpa o usuário e o Basic Auth no logout;
  - disponibiliza `hasRole(...roles)`.
- `useAuth()`
  - retorna o contexto de autenticação;
  - lança erro caso seja usado fora de `AuthProvider`.

`hasRole` aceita vários perfis e retorna verdadeiro se o usuário possuir qualquer um deles.

### `src/api/authService.ts`

Contém as funções de autenticação e cadastro público.

`AuthenticatedUser`

Representa o usuário autenticado no frontend:

- `login`: nome de login;
- `roles`: perfis detectados;
- `clienteId`: identificador do cliente vinculado, quando houver.

`authenticateWithBasic(login, senha)`

Realiza o login HTTP Basic e tenta descobrir o perfil do usuário por meio de chamadas progressivas à API:

1. ativa o cabeçalho Basic;
2. tenta `GET /usuarios`;
3. se der certo, procura o usuário pelo login e usa seus perfis;
4. em caso de erro diferente de `401`, tenta `GET /clientes`;
5. se funcionar, considera o usuário como `ATENDENTE`;
6. caso contrário, tenta `GET /imoveis`;
7. se funcionar, considera o usuário como `CLIENTE`;
8. se houver qualquer falha durante o processo, limpa o Basic Auth e lança o erro.

Observação: essa técnica detecta perfis pelas autorizações dos endpoints. Ela pode não representar todos os perfis simultâneos de um usuário. Quando o endpoint `/usuarios` retorna o usuário encontrado, os perfis reais vindos da API são utilizados.

`registerPublicUser(payload)`

- envia `POST /usuarios/cadastrar`;
- cria uma conta pelo fluxo público;
- espera uma resposta `UsuarioResponse`.

### `src/components/ProtectedRoute.tsx`

Protege páginas no React Router.

Propriedades:

- `children`: conteúdo que só será renderizado com a autorização adequada;
- `allowedRoles`: lista opcional de perfis permitidos.

Comportamento:

- sem usuário: redireciona para `/login`;
- sem perfil permitido: redireciona para `/`;
- com autenticação e perfil permitido: renderiza o conteúdo.

## 9. Cliente HTTP

### `src/api/client.ts`

É a configuração central do Axios.

Exportações:

- `apiClient`
  - instância Axios com `baseURL` e cabeçalho JSON;
- `setBasicAuth(login, senha)`
  - converte `login:senha` para Base64;
  - salva o texto `Basic <credenciais>`;
- `clearBasicAuth()`
  - remove o cabeçalho armazenado;
- `extractApiErrorMessage(error)`
  - converte erros Axios ou JavaScript em mensagens legíveis.

O interceptor de requisição adiciona `Authorization` em todas as chamadas quando existe autenticação e a requisição ainda não define esse cabeçalho.

Formato da extração de erro:

1. erro da API com `erros`: concatena campo e mensagem;
2. `mensagem`;
3. `detail`;
4. `titulo`;
5. `message`;
6. status `401`: credenciais inválidas ou sessão expirada;
7. status `403`: ausência de permissão;
8. status `404`: recurso não encontrado;
9. mensagem padrão do Axios;
10. mensagem de `Error`;
11. mensagem genérica.

## 10. Serviços da API

Todos os serviços são objetos que agrupam operações relacionadas ao recurso.

### `src/api/imovelService.ts`

Operações de imóveis:

- `listar()`: `GET /imoveis`;
- `listarPaginado(numPagina, tamanhoPagina)`: `GET /imoveis/paginado`;
  - parâmetros padrão: página `0`, tamanho `4`;
- `pesquisar(filtro)`: `GET /imoveis/pesquisa`;
  - remove valores vazios, `undefined` e `null`;
- `buscarPorId(id)`: `GET /imoveis/{id}`;
- `criar(data)`: `POST /imoveis`;
- `atualizar(id, data)`: `PUT /imoveis/{id}`;
- `excluir(id)`: `DELETE /imoveis/{id}`.

### `src/api/clienteService.ts`

Operações de clientes:

- `listar()`: `GET /clientes`;
- `buscarPorId(id)`: `GET /clientes/{id}`;
- `criar(data)`: `POST /clientes`;
- `atualizar(id, data)`: `PUT /clientes/{id}`;
- `excluir(id)`: `DELETE /clientes/{id}`.

### `src/api/locacaoService.ts`

Operações de locações:

- `listar()`: `GET /locacoes`;
- `buscarPorId(id)`: `GET /locacoes/{id}`;
- `criar(data)`: `POST /locacoes`;
- `atualizar(id, data)`: `PUT /locacoes/{id}`;
- `excluir(id)`: `DELETE /locacoes/{id}`.

### `src/api/usuarioService.ts`

Operações de usuários e perfis:

- `listar()`: `GET /usuarios`;
- `buscarPorId(id)`: `GET /usuarios/{id}`;
- `criar(data)`: `POST /usuarios`;
- `atualizarPerfis(id, data)`: `PUT /usuarios/{id}/perfis`;
- `excluir(id)`: `DELETE /usuarios/{id}`;
- `listarPerfis()`: `GET /perfis`.

## 11. Tipos TypeScript

### `src/types/index.ts`

Define os tipos compartilhados entre contextos, páginas e serviços.

Tipos principais:

- `Role`: `ADMIN`, `ATENDENTE` ou `CLIENTE`;
- `StatusLocacao`: `ATIVO` ou `INATIVO`.

`PerfilResponse`

- `id`: identificador do perfil;
- `nome`: nome do perfil.

`UsuarioResponse`

- `id`;
- `login`;
- `perfis`;
- `clienteId`, opcional.

`UsuarioCadastroPublicoRequest`

- `login`;
- `senha`;
- `clienteId`, opcional.

`UsuarioAdminRequest`

- `login`;
- `senha`;
- `perfis`, opcional;
- `clienteId`, opcional.

`AtualizarPerfisRequest`

- `perfis`: lista de perfis.

`ClienteRequest` e `ClienteResponse`

Campos comuns:

- `nomeCliente`;
- `cpf`;
- `telefone`;
- `email`;
- `dtNascimento`.

`ClienteResponse` também possui `id`.

`ImovelRequest` e `ImovelResponse`

- `tipoImovel`;
- `endereco`;
- `cep`;
- `dormitorios`;
- `banheiros`;
- `suites`;
- `metragem`;
- `valorAluguelSug`;
- `obs`, opcional.

`ImovelResponse` também possui `id`.

`ImovelFiltroRequest`

Versão opcional dos campos de imóvel usada na pesquisa.

`LocacaoRequest`

- objeto completo de imóvel;
- objeto completo do inquilino;
- `ativo`;
- datas de início e término;
- dia de vencimento;
- percentual de multa;
- observações opcionais.

`LocacaoResponse`

- `id`;
- objeto de imóvel;
- objeto de inquilino;
- status;
- período;
- dia de vencimento;
- percentual de multa;
- `valorAluguel`, opcional;
- observações, opcionais.

`ApiErrorField`

- `campo`;
- `mensagem`.

`ApiErrorResponse`

Agrupa possíveis formatos de erro da API.

## 12. Componentes reutilizáveis

### `src/components/Alert.tsx`

Componente de feedback visual.

`AlertProps`

- `type`: `error` ou `success`;
- `message`: texto exibido;
- `onClose`: função opcional para fechar o alerta.

Comportamento:

- erro usa vermelho;
- sucesso usa verde;
- um botão com `X` aparece quando `onClose` existe.

### `src/components/Modal.tsx`

Cria uma janela modal fixa sobre o conteúdo.

`ModalProps`

- `open`: controla se o modal é exibido;
- `title`: título da janela;
- `onClose`: fecha o modal;
- `children`: conteúdo interno.

O modal usa posição fixa, fundo semitransparente, limite de altura e área com rolagem vertical.

### `src/components/StatusBadge.tsx`

Contém dois componentes.

`StatusBadge({ status })`

- converte o status para maiúsculas;
- `ATIVO` recebe estilo verde;
- qualquer outro valor recebe estilo cinza;
- exibe sempre o texto normalizado `ATIVO` ou `INATIVO`.

`RoleBadge({ role })`

- exibe um perfil com uma cor por tipo:
  - `ADMIN`: roxo;
  - `ATENDENTE`: azul;
  - `CLIENTE`: amarelo;
  - perfil desconhecido: cinza.

### `src/components/Layout.tsx`

Define o layout autenticado: barra lateral, navegação e área principal.

Funções internas:

- `handleLogout`
  - chama `logout()` do contexto;
  - navega para `/login`.

Itens de navegação:

- Dashboard: todos os usuários;
- Imóveis: todos os usuários;
- Clientes: somente `ADMIN` e `ATENDENTE`;
- Locações: todos os usuários;
- Usuários & Perfis: somente `ADMIN`.

O componente destaca o item cuja URL é igual ao caminho atual e usa `Outlet` para renderizar a página da rota filha.

O rodapé da barra lateral mostra o login atual, os perfis e o botão de sair.

## 13. Páginas

### `src/pages/LoginPage.tsx`

Página de autenticação.

Estados principais:

- `login`;
- `senha`;
- `error`;
- `loading`.

Funções:

- `handleSubmit`
  - impede o envio tradicional do formulário;
  - limpa erros;
  - ativa o estado de carregamento;
  - chama `auth.login`;
  - em sucesso, navega para `/`;
  - em erro, usa `extractApiErrorMessage`;
  - libera o botão no final.
- `fillDemo`
  - preenche os campos com uma conta demonstrativa.

A página disponibiliza atalhos para as contas padrão `admin`, `atendente` e `cliente`.

### `src/pages/RegisterPage.tsx`

Página pública de cadastro de usuário.

Estados principais:

- `login`;
- `senha`;
- `clienteId`;
- `error`;
- `success`;
- `loading`.

`handleSubmit`

1. impede o envio tradicional;
2. transforma o ID informado em número;
3. valida login e senha;
4. chama `registerPublicUser`;
5. mostra confirmação;
6. redireciona para `/login` após 1,5 segundos;
7. converte possíveis erros da API em mensagens.

### `src/pages/DashboardPage.tsx`

Exibe indicadores gerais.

Indicadores carregados:

- quantidade de imóveis;
- quantidade de clientes, somente para `ADMIN` e `ATENDENTE`;
- quantidade de locações ativas;
- quantidade de usuários, somente para `ADMIN`.

Regra de locação ativa:

```text
String(l.ativo).toUpperCase() === 'ATIVO'
```

Uma locação é considerada ativa pelo valor do status, não pela comparação das datas.

O efeito `useEffect`:

- impede atualizações se o componente for desmontado;
- faz chamadas em paralelo para imóveis e locações;
- faz chamadas adicionais conforme os perfis;
- atualiza os cartões;
- mostra o estado de carregamento como `...`;
- converte erros em `Alert`.

Cada cartão leva a uma rota correspondente.

### `src/pages/ClientesPage.tsx`

Página de gerenciamento de clientes.

Estado principal:

- lista de clientes;
- carregamento;
- mensagens de erro e sucesso;
- modal;
- modo de criação ou edição;
- formulário;
- estado de salvamento.

Constante `EMPTY_CLIENTE`

É o formulário inicial vazio.

Funções:

- `loadClientes`
  - chama `clienteService.listar`;
  - atualiza a tabela;
  - controla carregamento e erros.
- `openCreate`
  - limpa o formulário;
  - remove o ID de edição;
  - abre o modal.
- `openEdit(cliente)`
  - copia os dados do cliente para o formulário;
  - define `editingId`;
  - abre o modal.
- `handleSave`
  - valida os dados;
  - usa `PUT` ao editar;
  - usa `POST` ao criar;
  - recarrega a tabela;
  - fecha o modal em caso de sucesso.
- `handleDelete(id)`
  - solicita confirmação;
  - exclui o cliente;
  - recarrega a tabela.

Campos do formulário:

- nome;
- CPF com 11 dígitos;
- telefone;
- e-mail;
- data de nascimento.

### `src/pages/ImoveisPage.tsx`

Página principal de consulta e gerenciamento de imóveis.

Permissões:

- `ADMIN` e `ATENDENTE`: podem criar, editar e excluir;
- `CLIENTE`: pode visualizar a lista e os resultados da pesquisa.

Estados principais:

- imóveis;
- filtro;
- página atual;
- paginação ativa ou inativa;
- tamanho da página fixo em `4`;
- formulário de criação ou edição;
- mensagens e carregamento.

Funções:

- `loadImoveis`
  - usa `listarPaginado` quando a paginação está ativa;
  - usa `listar` quando está inativa.
- `handleSearch`
  - envia os filtros ao endpoint de pesquisa;
  - substitui a lista pelos resultados.
- `openCreate`
  - restaura o objeto vazio padrão;
  - abre o modal.
- `openEdit(imovel)`
  - copia o imóvel selecionado para o formulário.
- `handleSave`
  - valida o imóvel;
  - cria ou atualiza;
  - recarrega os dados.
- `handleDelete(id)`
  - pede confirmação;
  - exclui e recarrega.

O filtro permite pesquisar por:

- tipo;
- endereço;
- CEP.

Na paginação:

- página começa em zero internamente;
- interface exibe `numPagina + 1`;
- anterior é desativada na primeira página;
- próxima é desativada quando existem menos que quatro registros.

Campos do formulário:

- tipo;
- endereço;
- CEP;
- dormitórios;
- banheiros;
- suítes;
- metragem;
- valor sugerido;
- observações.

### `src/pages/LocacoesPage.tsx`

Página de consulta e gerenciamento de locações.

Permissões:

- `ADMIN` e `ATENDENTE`: podem criar, editar e excluir;
- `CLIENTE`: pode consultar a lista, mas não recebe ações administrativas.

Dados carregados:

- locações;
- imóveis;
- clientes, somente para equipe administrativa.

Estados principais:

- IDs selecionados de imóvel e inquilino;
- status;
- datas;
- dia de vencimento;
- percentual de multa;
- observações;
- carregamento e mensagens.

`estimatedTotal`

Usa `useMemo` para calcular uma estimativa:

```text
dias do período × valorAluguelSug do imóvel
```

O cálculo considera a diferença entre `dataFim` e `dataInicio`. Não é uma consulta à API nem substitui `valorAluguel` retornado pelo backend.

Funções:

- `loadData`
  - carrega locações e imóveis em paralelo;
  - carrega clientes apenas para equipe administrativa.
- `openCreate`
  - começa com status `ATIVO`;
  - usa o primeiro imóvel e o primeiro cliente disponíveis;
  - define vencimento para `10`;
  - define multa para `2.0`;
  - limpa datas e observações.
- `openEdit(loc)`
  - normaliza o status;
  - copia imóvel, inquilino, período e valores para o formulário.
- `handleSave`
  - encontra os objetos completos pelo ID selecionado;
  - valida o payload;
  - cria ou atualiza;
  - recarrega dados.
- `handleDelete(id)`
  - confirma;
  - exclui;
  - recarrega.

A tabela mostra:

- ID;
- endereço do imóvel;
- nome do inquilino;
- período;
- valor calculado pela API;
- status;
- ações para equipe administrativa.

### `src/pages/UsuariosPage.tsx`

Página exclusiva para `ADMIN`.

Dados carregados:

- usuários;
- perfis disponíveis.

Estados principais:

- usuário em edição;
- perfis selecionados;
- login e senha;
- ID do cliente;
- modal de criação;
- modal de alteração de perfis;
- mensagens e carregamento.

Funções:

- `loadData`
  - chama em paralelo `listar` e `listarPerfis`.
- `togglePerfil(list, setList, nome)`
  - adiciona ou remove um perfil da lista.
- `handleCreate`
  - valida login e senha;
  - envia usuário criado com perfis e vínculo opcional;
  - recarrega os dados.
- `handleUpdatePerfis`
  - exige pelo menos um perfil;
  - atualiza os perfis do usuário;
  - recarrega os dados.
- `handleDelete(id)`
  - confirma;
  - exclui;
  - recarrega.

A tabela mostra ID, login, perfis, cliente vinculado e ações.

## 14. Validações

### `src/utils/validators.ts`

Contém validações locais feitas antes das chamadas à API.

`validateCliente(data)`

Valida:

- nome não vazio e máximo de 255 caracteres;
- CPF com exatamente 11 dígitos numéricos;
- telefone não vazio e máximo de 12 caracteres;
- e-mail preenchido, válido e máximo de 100 caracteres;
- data de nascimento no passado, quando informada.

`validateImovel(data)`

Valida:

- tipo obrigatório e máximo de 50 caracteres;
- endereço obrigatório e máximo de 255 caracteres;
- CEP obrigatório e máximo de 10 caracteres;
- dormitórios maior ou igual a zero;
- banheiros maior ou igual a zero;
- suítes maior ou igual a zero;
- metragem mínima de 1;
- valor sugerido maior ou igual a zero.

`validateLocacao(data)`

Valida:

- imóvel selecionado;
- inquilino selecionado;
- data inicial preenchida;
- data final preenchida;
- data final não anterior nem igual ao hoje;
- data final posterior à inicial;
- dia de vencimento entre 1 e 31;
- percentual de multa maior ou igual a zero.

`validateUsuario(data)`

Valida:

- login com 3 a 50 caracteres;
- senha com pelo menos 4 caracteres.

As validações locais são complementares às validações da API, não substituem a segurança do backend.

## 15. Regras de status e permissões

### Locação ativa

No frontend, uma locação é ativa quando o status normalizado é `ATIVO`.

```text
ATIVO   -> ativa
INATIVO -> inativa
```

O dashboard conta locações pelo campo `ativo`. As datas não são usadas para determinar automaticamente esse status.

### Perfis

`ADMIN`

- acesso ao dashboard;
- acesso a imóveis;
- acesso a clientes;
- acesso a locações;
- acesso à administração de usuários;
- ações de edição conforme a página.

`ATENDENTE`

- acesso ao dashboard;
- acesso a imóveis;
- acesso a clientes;
- acesso a locações;
- ações administrativas de imóveis, clientes e locações.

`CLIENTE`

- acesso ao dashboard;
- acesso a imóveis;
- acesso a locações;
- sem acesso a clientes;
- sem acesso a usuários;
- sem ações de criação, edição ou exclusão de imóveis e locações.

## 16. Estilos

### `src/index.css`

Arquivo global mínimo.

- importa Tailwind CSS;
- aplica fundo slate claro ao `body`;
- aplica cor de texto e suavização de fonte.

### `src/App.css`

Contém estilos auxiliares de demonstração do template Vite/React. Atualmente não é importado por `src/main.tsx` ou `src/App.tsx`, portanto não participa da renderização padrão do projeto.

### Tailwind

Os componentes usam classes utilitárias diretamente no JSX/TSX. O plugin Tailwind é configurado em `vite.config.ts`.

## 17. Arquivos de configuração

### `package.json`

Define metadados, dependências e scripts.

Scripts:

- `npm run dev`: inicia o servidor Vite;
- `npm run build`: executa o build TypeScript e Vite;
- `npm run lint`: executa Oxlint;
- `npm run preview`: serve a versão compilada.

### `package-lock.json`

Registra as versões exatas das dependências instaladas e é usado pelo npm para instalações reprodutíveis.

### `vite.config.ts`

Configura:

- plugin React;
- plugin Tailwind;
- servidor de desenvolvimento;
- proxy `/api` para a API local na porta `8080`;
- remoção do prefixo `/api` na chamada ao backend.

### `tsconfig.json`

Arquivo raiz do TypeScript que referencia:

- `tsconfig.app.json`;
- `tsconfig.node.json`.

### `tsconfig.app.json`

Configura a compilação do código React em `src`:

- alvo ES2023;
- bibliotecas DOM e ES2023;
- resolução de módulos no modo bundler;
- JSX React;
- `noEmit`;
- verificações para variáveis e parâmetros não usados;
- detecção obrigatória de módulos.

### `tsconfig.node.json`

Configura a compilação das ferramentas Node do projeto:

- inclui `vite.config.ts`;
- usa tipos Node;
- usa módulo NodeNext;
- não gera arquivos.

### `.oxlintrc.json`

Configura Oxlint.

Plugins ativos:

- React;
- TypeScript;
- Oxc.

Regras relevantes:

- hooks do React devem seguir as regras oficiais;
- exportações de componentes têm alerta específico.

### `.gitignore`

Ignora:

- `node_modules`;
- `dist`;
- logs;
- configurações locais;
- diretórios de IDE;
- arquivos temporários comuns.

### `index.html`

Documento HTML inicial do Vite.

- define idioma inglês;
- define codificação UTF-8;
- configura favicon;
- configura viewport responsiva;
- cria o elemento `#root`;
- carrega `src/main.tsx`.

É possível corrigir o atributo `lang` para `pt-BR`, mas isso não altera o funcionamento atual.

## 18. Arquivos públicos e ativos

### `public/favicon.svg`

Ícone usado pelo navegador e configurado em `index.html`.

### `public/icons.svg`

Coleção SVG com símbolos usados como recurso estático. O projeto não referencia esses símbolos diretamente por nome nos componentes atuais.

### `src/assets/hero.png`

Imagem armazenada em assets. Não há referência direta atual a ela nos componentes examinados.

### `src/assets/react.svg`

Ícone padrão do React usado pelo template inicial. Não é referenciado pelos componentes atuais.

### `src/assets/vite.svg`

Ícone padrão do Vite usado pelo template inicial. Não é referenciado pelos componentes atuais.

## 19. Estrutura completa resumida

```text
imobiliaria-client/
├── public/
│   ├── favicon.svg
│   └── icons.svg
├── src/
│   ├── api/
│   │   ├── authService.ts
│   │   ├── clienteService.ts
│   │   ├── client.ts
│   │   ├── imovelService.ts
│   │   ├── locacaoService.ts
│   │   └── usuarioService.ts
│   ├── assets/
│   │   ├── hero.png
│   │   ├── react.svg
│   │   └── vite.svg
│   ├── components/
│   │   ├── Alert.tsx
│   │   ├── Layout.tsx
│   │   ├── Modal.tsx
│   │   ├── ProtectedRoute.tsx
│   │   └── StatusBadge.tsx
│   ├── context/
│   │   └── AuthContext.tsx
│   ├── pages/
│   │   ├── ClientesPage.tsx
│   │   ├── DashboardPage.tsx
│   │   ├── ImoveisPage.tsx
│   │   ├── LoginPage.tsx
│   │   ├── LocacoesPage.tsx
│   │   ├── RegisterPage.tsx
│   │   └── UsuariosPage.tsx
│   ├── types/
│   │   └── index.ts
│   ├── utils/
│   │   └── validators.ts
│   ├── App.css
│   ├── App.tsx
│   ├── index.css
│   └── main.tsx
├── .gitignore
├── .oxlintrc.json
├── index.html
├── package-lock.json
├── package.json
├── tsconfig.app.json
├── tsconfig.json
├── tsconfig.node.json
└── vite.config.ts
```

## 20. Fluxos principais

### Login

```text
LoginPage
  -> AuthContext.login
  -> authenticateWithBasic
  -> setBasicAuth
  -> testes progressivos dos endpoints
  -> AuthContext salva usuário
  -> navegação para /
```

### Logout

```text
Layout.handleLogout
  -> AuthContext.logout
  -> clearBasicAuth
  -> usuário passa a null
  -> navegação para /login
```

### Criar ou editar cliente

```text
ClientesPage
  -> formulário
  -> validateCliente
  -> clienteService.criar ou atualizar
  -> apiClient
  -> recarregar clientes
  -> fechar modal
```

### Criar ou editar imóvel

```text
ImoveisPage
  -> formulário
  -> validateImovel
  -> imovelService.criar ou atualizar
  -> apiClient
  -> recarregar imóveis
  -> fechar modal
```

### Criar ou editar locação

```text
LocacoesPage
  -> selecionar imóvel e cliente
  -> informar período e status
  -> validateLocacao
  -> locacaoService.criar ou atualizar
  -> apiClient
  -> recarregar locações
  -> fechar modal
```

### Administrar perfis

```text
UsuariosPage
  -> carregar usuários e perfis
  -> selecionar perfis
  -> usuarioService.atualizarPerfis
  -> apiClient
  -> recarregar dados
```
