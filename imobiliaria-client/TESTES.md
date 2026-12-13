# Testes funcionais - API e Frontend

Roteiro para validar o funcionamento da aplicação imobiliária no navegador e sua integração com a API.

## Preparação

1. Inicie a API Spring Boot na porta `8080`.
2. Inicie o frontend com `npm run dev`.
3. Acesse a aplicação no navegador.
4. Use as contas padrão:
   - `admin` / `admin123`
   - `atendente` / `atendente123`
   - `cliente` / `cliente123`

## 1. Login

### Como fazer

1. Acesse a tela de login.
2. Informe login e senha.
3. Clique em **Entrar**.

### Deve estar correto

- Login válido autentica o usuário.
- Login inválido mostra uma mensagem de erro.
- A aplicação redireciona para o dashboard após o login.
- O login e os perfis aparecem na barra lateral.
- Logout desconecta o usuário e abre a tela de login.
- Um usuário desconectado não consegue abrir páginas protegidas.

### Perfis

Confirme os acessos:

- `ADMIN`: dashboard, imóveis, clientes, locações e usuários.
- `ATENDENTE`: dashboard, imóveis, clientes e locações.
- `CLIENTE`: dashboard, imóveis e locações.

## 2. Cadastro público

1. Na tela de login, clique em **Cadastre-se como Cliente**.
2. Informe um login válido e uma senha válida.
3. Informe um ID de cliente existente ou deixe o campo vazio.
4. Clique em **Cadastrar**.

Deve estar correto:

- Cadastro válido exibe sucesso.
- A aplicação redireciona para o login.
- O novo usuário consegue entrar.
- O novo usuário recebe o perfil `CLIENTE`.
- Login repetido deve ser recusado pela API.
- Login ou senha inválidos mostram mensagem de erro.

## 3. Dashboard

Entre com cada perfil e confira:

### Como fazer

1. Observe os cartões do dashboard.
2. Clique em cada cartão disponível.
3. Compare os valores exibidos com os dados da API.

### Deve estar correto

- Mostra a quantidade de imóveis.
- Mostra a quantidade de clientes para `ADMIN` e `ATENDENTE`.
- Mostra a quantidade de locações ativas.
- Mostra a quantidade de usuários somente para `ADMIN`.
- Cada cartão abre a página correspondente.
- Um locação com status `ATIVO` é contada como ativa.
- Uma locação com status `INATIVO` não é contada como ativa.
- As datas não mudam automaticamente o status da locação.

## 4. Imóveis

### Consultar

1. Acesse **Imóveis**.
2. Confirme que todos os imóveis cadastrados aparecem na tabela.

Deve estar correto:

- ID, tipo, endereço, CEP, detalhes e valor sugerido aparecem.
- Lista vazia mostra mensagem adequada.
- Erro da API aparece para o usuário.

### Pesquisar

Teste por:

- tipo;
- endereço;
- CEP;
- combinação dos três filtros.

Deve estar correto:

- Os resultados correspondem aos filtros informados.
- Pesquisa vazia não quebra a tela.
- O botão **Limpar** remove os filtros e recarrega a lista.

### Paginar

1. Clique em **Paginação: Inativa**.
2. Navegue pelas páginas.
3. Clique em **Anterior** e **Próxima**.

Deve estar correto:

- Cada página mostra até quatro imóveis.
- Não é possível voltar antes da primeira página.
- O botão **Próxima** é desativado no final da lista.
- Desativar a paginação volta para a lista completa.

### Criar

1. Entre como `ADMIN` ou `ATENDENTE`.
2. Clique em **Novo Imóvel**.
3. Preencha todos os campos.
4. Clique em **Salvar**.

Deve estar correto:

- Dados válidos criam o imóvel.
- O novo imóvel aparece na tabela.
- Tipo, endereço e CEP obrigatórios não podem ficar vazios.
- Dormitórios, banheiros e suítes não podem ser negativos.
- Metragem deve ser pelo menos `1`.
- Valor sugerido não pode ser negativo.

### Editar

1. Clique em editar em um imóvel.
2. Altere os dados.
3. Clique em **Salvar**.

Deve estar correto:

- Os dados existentes aparecem no formulário.
- O imóvel é atualizado na API e na tabela.
- Cancelar não altera o imóvel.

### Excluir

1. Clique em excluir.
2. Confirme ou cancele.

Deve estar correto:

- Cancelar mantém o imóvel.
- Confirmar exclui o imóvel.
- A tabela é atualizada.
- Erros da API, como imóvel relacionado a uma locação, são exibidos.

Somente `ADMIN` e `ATENDENTE` devem ver e usar os botões de criação, edição e exclusão.

## 5. Clientes

Somente `ADMIN` e `ATENDENTE` podem acessar esta página.

### Consultar

Deve estar correto:

- Todos os clientes aparecem na tabela.
- Nome, CPF, telefone, e-mail e data de nascimento são exibidos.
- Lista vazia mostra mensagem adequada.

### Criar

1. Clique em **Novo Cliente**.
2. Preencha nome, CPF, telefone, e-mail e data de nascimento.
3. Clique em **Salvar**.

Deve estar correto:

- Cliente válido é criado.
- Nome não pode ficar vazio.
- CPF deve possuir exatamente 11 números.
- Telefone não pode ficar vazio.
- E-mail deve possuir formato válido.
- Data de nascimento deve ser no passado.
- CPF duplicado, quando proibido pela API, deve ser recusado.

### Editar

1. Clique em editar.
2. Altere os dados.
3. Clique em **Salvar**.

Deve estar correto:

- Dados existentes aparecem no formulário.
- Alterações são exibidas na tabela.
- Cancelar não altera o cliente.

### Excluir

1. Clique em excluir.
2. Confirme ou cancele.

Deve estar correto:

- Cliente é removido após confirmar.
- Cliente relacionado a locação ou usuário pode ser recusado pela API.
- O erro deve aparecer na tela.

## 6. Locações

### Consultar

1. Acesse **Locações**.
2. Confirme os registros apresentados.

Deve estar correto:

- Endereço do imóvel aparece.
- Nome do inquilino aparece.
- Data inicial e data final aparecem.
- Valor da locação aparece.
- Status aparece como ativo ou inativo.

### Criar

Somente `ADMIN` e `ATENDENTE` podem criar locações.

1. Clique em **Nova Locação**.
2. Selecione imóvel e inquilino.
3. Informe as datas.
4. Informe dia de vencimento e percentual de multa.
5. Selecione o status.
6. Informe observações, se necessário.
7. Clique em **Salvar**.

Deve estar correto:

- Locação válida é criada.
- Imóvel e inquilino são obrigatórios.
- Data final não pode ser anterior à data inicial.
- O período não pode estar vencido.
- Dia de vencimento deve estar entre 1 e 31.
- Percentual de multa não pode ser negativo.
- O período não pode entrar em conflito com outra locação do mesmo imóvel.
- Status ativo ou inativo é salvo corretamente.

### Total estimado

Ao preencher imóvel e período:

- O total estimado usa o valor sugerido do imóvel.
- Total muda conforme o período.
- Total muda conforme o imóvel selecionado.
- O valor exibido na tabela deve ser o valor definitivo retornado pela API.

### Editar

1. Clique em editar em uma locação.
2. Confirme os dados existentes.
3. Altere datas, status ou outros campos.
4. Clique em **Salvar**.

Deve estar correto:

- Dados existentes são carregados no formulário.
- Atualização aparece na tabela.
- Conflito de período é recusado pela API.
- Cancelar não altera a locação.

### Excluir

1. Clique em excluir.
2. Confirme ou cancele.

Deve estar correto:

- Cancelar mantém a locação.
- Confirmar remove a locação.
- A tabela é atualizada.
- O dashboard é atualizado.

## 7. Usuários e perfis

Somente `ADMIN` pode acessar esta página.

### Consultar

Deve estar correto:

- ID, login, perfis e cliente vinculado aparecem.
- Perfis são exibidos por identificador visual.

### Criar usuário

1. Clique em **Novo Usuário**.
2. Informe login e senha.
3. Selecione perfis.
4. Informe um cliente vinculado, se necessário.
5. Clique em **Criar**.

Deve estar correto:

- Login deve possuir entre 3 e 50 caracteres.
- Senha deve possuir pelo menos 4 caracteres.
- Pelo menos um perfil deve ser selecionado.
- Vínculo com cliente inexistente é recusado pela API.
- Usuário válido aparece na tabela.

### Alterar perfis

1. Clique no botão de perfis de um usuário.
2. Selecione ou desmarque perfis.
3. Clique em **Atualizar**.

Deve estar correto:

- Perfis atuais começam selecionados.
- Não é permitido remover todos os perfis.
- A nova configuração aparece na tabela.
- O usuário pode perder ou ganhar acesso conforme os perfis atualizados.

### Excluir usuário

1. Clique em excluir.
2. Confirme ou cancele.

Deve estar correto:

- Confirmar exclui o usuário.
- Cancelar mantém o usuário.
- O sistema pode impedir excluir o usuário logado ou uma conta protegida.

## 8. Validação funcional da integração

Em todos os formulários, teste:

- campo obrigatório vazio;
- número negativo;
- data inválida;
- período inválido;
- seleção vazia;
- dados válidos;
- login ou senha incorretos;
- recurso não encontrado;
- usuário sem permissão;
- API desligada;

Deve estar correto:

- Validação incorreta impede o cadastro ou atualização.
- Validação local mostra mensagem clara.
- Resposta da API é mostrada ao usuário.
- O frontend não deixa o formulário aberto como se a operação tivesse sido concluída.
- O sistema não mostra sucesso sem confirmação da API.

## 9. Fluxo integrado completo

Execute uma vez com dados reais:

1. Entre como `ADMIN`.
2. Cadastre um cliente.
3. Cadastre um imóvel.
4. Crie uma locação vinculando cliente e imóvel.
5. Confirme que a locação aparece na tabela.
6. Confirme o status `ATIVO`.
7. Confira o valor na tabela.
8. Confira o dashboard contando a locação ativa.
9. Edite a locação para `INATIVO`.
10. Confira o dashboard sem contar essa locação como ativa.
11. Exclua a locação.
12. Confira que cliente e imóvel continuam cadastrados.
13. Saia da conta administrativa.
14. Entre como `CLIENTE` e confira que somente consulta é permitida.

O projeto está funcionalmente correto quando todas as operações acima funcionam sem erro inesperado e os dados permanecem consistentes entre frontend, API e banco.
