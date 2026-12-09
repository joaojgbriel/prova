<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Finalizar Pedido - Loja Web</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>

<header class="topo">
    <div class="container topo-conteudo">
        <h1>Loja Web</h1>
        <nav class="menu">
            <a href="${ctx}/">Início</a>
            <a href="${ctx}/produtos">Produtos</a>
            <a href="${ctx}/carrinho">Carrinho <span class="contador">${quantidadeTotal}</span></a>
            <a href="${ctx}/pedidos">Pedidos</a>
        </nav>

        <div class="usuario">
            <span class="usuario-nome">Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/>!</span>
            <a class="btn btn-secundario btn-pequeno" href="${ctx}/logout">Sair</a>
        </div>
    </div>
</header>

<main class="container secao">

    <div class="titulo-pagina">
        <div>
            <h2>Finalizar pedido</h2>
            <p>Confira os dados antes de confirmar a compra.</p>
        </div>
    </div>

    <%-- Aparece se a gravação do pedido falhar (rollback). O carrinho continua na sessão. --%>
    <c:if test="${not empty erro}">
        <div class="mensagem erro"><c:out value="${erro}"/></div>
    </c:if>

    <%-- Dados do cliente: vêm do objeto usuarioLogado guardado na HttpSession. --%>
    <section class="card checkout-card">
        <h3>Cliente</h3>
        <p><strong>Nome:</strong> <c:out value="${sessionScope.usuarioLogado.nome}"/></p>
        <p><strong>E-mail:</strong> <c:out value="${sessionScope.usuarioLogado.email}"/></p>
    </section>

    <section class="card checkout-card">
        <h3>Itens do pedido</h3>

        <table>
            <thead>
                <tr>
                    <th>Produto</th>
                    <th>Quantidade</th>
                    <th>Preço</th>
                    <th>Subtotal</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${itens}">
                    <tr>
                        <td>${item.produto.icone} <c:out value="${item.produto.nome}"/></td>
                        <td>${item.quantidade}</td>
                        <td><fmt:formatNumber value="${item.produto.preco}" type="currency"/></td>
                        <td><fmt:formatNumber value="${item.subtotal}" type="currency"/></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <p class="total-pedido">
            <strong>Total do pedido:</strong>
            <fmt:formatNumber value="${valorTotal}" type="currency"/>
        </p>
    </section>

    <%-- POST /pedidos: grava o pedido e os itens no banco. --%>
    <div class="acoes-checkout">
        <form action="${ctx}/pedidos" method="post">
            <button class="btn btn-primario" type="submit">
                Confirmar pedido
            </button>
        </form>
        <a href="${ctx}/carrinho">Voltar ao carrinho</a>
    </div>

</main>

<footer>
    <div class="container">
        Programação para Web I
    </div>
</footer>

</body>
</html>
