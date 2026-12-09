# Loja Web

**Aluno:** João Gabriel Sousa Carvalho
**Disciplina:** Programação para Web I

Continuação da loja que fizemos nas atividades anteriores. Agora os usuários, os produtos e os pedidos ficam no PostgreSQL. O carrinho e o usuário logado continuam na sessão.

Nessa etapa eu adicionei:

- os DAOs de usuário, produto e pedido;
- um filtro de UTF-8 e um filtro de login, que bloqueia as páginas da loja para quem não entrou;
- um listener que guarda a hora em que a aplicação iniciou e testa o banco, e outro que conta as sessões ativas;
- a tela de checkout e a gravação do pedido, com commit/rollback.

## Como rodar no Codespaces

1. No GitHub, vá em **Code → Codespaces → Create codespace on main**. O PostgreSQL já sobe junto, por causa da pasta `.devcontainer`.
2. No terminal:
   ```bash
   mvn jetty:run
   ```
3. Na aba **PORTS**, deixe a porta **8080** como **Public**.
4. Abra o link da porta 8080.

As tabelas e os produtos são criados sozinhos na primeira vez que a aplicação sobe.

## Login para teste

- carlos@email.com / 123456
- ana@email.com / 123456

O usuário inativo@email.com existe, mas está com `ativo = false`, então o login dele não funciona.

## Endpoints

| URL | Para que serve |
|---|---|
| `/` | página inicial (pública) |
| `/login` e `/logout` | entrar e sair |
| `/produtos` | lista de produtos |
| `/carrinho` | carrinho da sessão |
| `/checkout` | conferir o pedido antes de confirmar |
| `/pedidos` | confirma o pedido (POST) e mostra meus pedidos (GET) |

`/produtos`, `/carrinho`, `/checkout` e `/pedidos` precisam de login. Sem login, o filtro manda para `/login`.

## Testando o fechamento do pedido

1. Entre com o Carlos.
2. Adicione alguns produtos ao carrinho.
3. No carrinho, clique em **Finalizar compra**.
4. Confira os dados e clique em **Confirmar pedido**.
5. Vai aparecer a mensagem de pedido confirmado, e o carrinho fica vazio.

Para ver no banco:

```bash
psql -h localhost -U lojaweb -d lojaweb
SELECT * FROM pedido;
SELECT * FROM pedido_item;
```

A senha do banco é `lojaweb123`.
