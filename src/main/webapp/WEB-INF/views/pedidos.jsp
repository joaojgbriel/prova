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
    <title>Meus pedidos - Loja Web</title>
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
            <a class="ativo" href="${ctx}/pedidos">Pedidos</a>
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
            <h2>Meus pedidos</h2>
            <p>Pedidos gravados no banco de dados para a sua conta.</p>
        </div>
    </div>

    <%-- Confirmação: aparece logo depois do POST /pedidos dar certo. --%>
    <c:if test="${not empty confirmado}">
        <div class="mensagem sucesso">
            Pedido nº <strong><c:out value="${confirmado}"/></strong> confirmado com sucesso!
            Seu carrinho foi esvaziado.
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty pedidos}">
            <div class="aviso">
                Você ainda não fez nenhum pedido. <a href="${ctx}/produtos">Ver produtos →</a>
            </div>
        </c:when>
        <c:otherwise>
            <section class="card">
                <table>
                    <thead>
                        <tr>
                            <th>Pedido</th>
                            <th>Data/hora</th>
                            <th>Itens</th>
                            <th>Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="pedido" items="${pedidos}">
                            <tr>
                                <td>#${pedido.id}</td>
                                <td>${pedido.dataHoraFormatada}</td>
                                <td>${pedido.quantidadeItens}</td>
                                <td><fmt:formatNumber value="${pedido.total}" type="currency"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </section>
        </c:otherwise>
    </c:choose>

    <p>
        <a class="btn btn-secundario" href="${ctx}/produtos">Continuar comprando</a>
    </p>

</main>

<footer>
    <div class="container">
        Programação para Web I
    </div>
</footer>

</body>
</html>
