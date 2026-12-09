# Loja Web — E-commerce com PostgreSQL, Filters e Listeners

**Aluno:** João Gabriel Sousa Carvalho
**Disciplina:** Programação para Web I

## Descrição

Loja virtual em Java Web (Servlets, JSP, EL/JSTL e JDBC) que:

- busca **usuários** e **produtos** no **PostgreSQL** através de DAOs (`UsuarioDAO`, `ProdutoDAO`);
- mantém o usuário logado (`usuarioLogado`) e o **carrinho** (`carrinho`) na `HttpSession`;
- protege as páginas da loja com um **Servlet Filter** de autenticação;
- usa **Listeners** para registrar a hora de início da aplicação e contar as sessões ativas;
- permite **fechar o pedido**: grava `pedido` e `pedido_item` em uma única **transação JDBC**.

## Como executar no GitHub Codespaces

O projeto tem a pasta `.devcontainer`, que sobe dois contêineres:

| Contêiner | O que tem |
|---|---|
| `app` | Java 17 + Maven (onde o código roda) |
| `db` | PostgreSQL 16 (banco `lojaweb`, usuário `lojaweb`, senha `lojaweb123`) |

1. No repositório do GitHub: **Code → Codespaces → Create codespace on main**.
   O PostgreSQL já é iniciado automaticamente junto com o Codespace.
2. No terminal do Codespace, compile e inicie a aplicação:
   ```bash
   mvn clean package
   mvn jetty:run
   ```
   Na inicialização, o `AplicacaoListener` testa a conexão com o banco, cria as tabelas
   (`schema.sql`) e insere os dados iniciais (`data.sql`) na primeira execução.
3. Na aba **PORTS**, clique com o botão direito na porta **8080** → **Port Visibility → Public**.
4. Abra o endereço da porta 8080 (termina em `.app.github.dev`).

> Se você já tinha um Codespace aberto antes da pasta `.devcontainer` ser alterada, use
> **Ctrl+Shift+P → Codespaces: Rebuild Container** para o PostgreSQL ser criado.

Para conferir o banco pelo terminal:

```bash
psql -h localhost -U lojaweb -d lojaweb   # senha: lojaweb123
```

## Credenciais de teste

| E-mail | Senha | Situação |
|---|---|---|
| carlos@email.com | 123456 | ativo |
| ana@email.com | 123456 | ativo |
| inativo@email.com | 123456 | inativo (não consegue entrar) |

## Endpoints principais

| Método | URL | Acesso | O que faz |
|---|---|---|---|
| GET | `/` | público | Página principal ("Olá, nome", início da aplicação e sessões ativas) |
| GET / POST | `/login` | público | Formulário de login / autenticação no banco |
| GET | `/logout` | — | Invalida a sessão |
| GET | `/produtos` | protegido | Lista os produtos do PostgreSQL |
| GET | `/carrinho` | protegido | Mostra o carrinho da sessão |
| POST | `/carrinho/itens` | protegido | Adiciona um produto ao carrinho |
| DELETE | `/carrinho/itens?id={id}` | protegido | Remove um item |
| DELETE | `/carrinho` | protegido | Limpa o carrinho |
| GET | `/checkout` | protegido | Confere cliente, itens, subtotais e total |
| POST | `/pedidos` | protegido | Grava o pedido e os itens (transação) |
| GET | `/pedidos` | protegido | Confirmação e lista de pedidos do usuário |
| GET | `/assets/*` | público | CSS |

## Estrutura

```
dao/         ConnectionFactory, UsuarioDAO, ProdutoDAO, PedidoDAO
filter/      EncodingFilter, AutenticacaoFilter      (ordem definida no web.xml)
listener/    AplicacaoListener (ServletContextListener), SessaoListener (HttpSessionListener)
model/       Usuario, Produto, ItemCarrinho, Pedido
servlet/     Login, Logout, Produto, Carrinho, CarrinhoItem, Checkout, Pedido
```

### Banco de dados

```
usuario     (id, nome, email, senha, ativo)
produto     (id, nome, descricao, preco, ativo, icone)
pedido      (id, usuario_id -> usuario, data_hora, total)
pedido_item (id, pedido_id -> pedido, produto_id -> produto, quantidade, preco_unitario)
```

### Filtros

```
EncodingFilter  (/*)  ->  AutenticacaoFilter  ->  Servlet
```

- **EncodingFilter:** configura UTF-8 na requisição e na resposta.
- **AutenticacaoFilter:** em `/produtos`, `/carrinho`, `/carrinho/*`, `/checkout` e `/pedidos`, obtém a sessão
  com `getSession(false)`, verifica `usuarioLogado` e chama `chain.doFilter(...)` ou redireciona para `/login`.
  `/`, `/login` e `/assets/*` não passam por ele.

### Listeners

- **AplicacaoListener:** ao iniciar, grava `inicioAplicacao` no `ServletContext`, testa a conexão com o
  PostgreSQL e prepara as tabelas.
- **SessaoListener:** mantém `sessoesAtivas` no `ServletContext` com um `AtomicInteger`
  (incremento e decremento atômicos, seguros com várias sessões ao mesmo tempo).

## Como testar o fechamento do pedido

1. Acesse `/produtos` sem login → você é redirecionado para `/login`.
2. Entre com `carlos@email.com` / `123456`.
3. Em **Produtos**, adicione alguns itens (adicione o mesmo produto duas vezes para ver a quantidade 2).
4. Em **Carrinho**, clique em **Finalizar compra** → `GET /checkout`.
5. Confira nome, e-mail, itens, quantidades, subtotais e total. Clique em **Confirmar pedido** → `POST /pedidos`.
6. A página **Meus pedidos** mostra a confirmação e o carrinho fica vazio.
7. Confira no banco:
   ```bash
   psql -h localhost -U lojaweb -d lojaweb -c "SELECT * FROM pedido;" -c "SELECT * FROM pedido_item;"
   ```

Em caso de erro na gravação, o `PedidoDAO` executa `rollback()`, nada é gravado e o carrinho continua na sessão.

## Testes obrigatórios

| Teste | Como fazer | Resultado esperado |
|---|---|---|
| Login válido | `carlos@email.com` / `123456` | Vai para a página principal com "Olá, Carlos Lima!" |
| Login inválido | senha errada ou `inativo@email.com` | Mensagem "E-mail ou senha inválida." |
| Produtos do banco | `/produtos` | 5 produtos vindos da tabela `produto` |
| Recurso protegido sem login | `/produtos`, `/carrinho`, `/checkout` ou `/pedidos` em janela anônima | Redireciona para `/login` |
| Carrinho | Adicionar produtos | Itens e contador atualizados |
| Checkout | Finalizar compra | Dados do usuário e do carrinho corretos |
| Pedido | Confirmar pedido | Registros em `pedido` e `pedido_item` |
| Carrinho após sucesso | Abrir `/carrinho` | Vazio |
| Logout | Sair e acessar `/produtos` | Sessão invalidada, volta para `/login` |
| Contador de sessões | Abrir em janela anônima / sair | "Sessões ativas" sobe e desce no rodapé |
| `/assets/*` público | Abrir `/assets/css/style.css` sem login | CSS carrega normalmente |
