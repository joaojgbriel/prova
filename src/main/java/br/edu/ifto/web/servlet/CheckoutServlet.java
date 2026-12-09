package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.ItemCarrinho;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

/**
 * Recurso: /checkout
 *
 * GET /checkout -> mostra os dados do cliente e os itens do carrinho para confirmar o pedido.
 *
 * Não verifica login aqui: quem garante que o usuário está logado é o AutenticacaoFilter.
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    static final String PAGINA_CHECKOUT = "/WEB-INF/views/checkout.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obterExistente(request);

        // Carrinho vazio: não há o que finalizar, volta para o carrinho.
        if (carrinho == null || carrinho.isEmpty()) {
            Redirecionar.para(response, request.getContextPath() + "/carrinho");
            return;
        }

        prepararDados(request, carrinho);
        request.getRequestDispatcher(PAGINA_CHECKOUT).forward(request, response);
    }

    /**
     * Coloca no request os dados que a checkout.jsp usa.
     * Também é usado pelo PedidoServlet quando a gravação falha e a página precisa ser mostrada de novo.
     * O nome e o e-mail do cliente a JSP lê direto de ${sessionScope.usuarioLogado}.
     */
    static void prepararDados(HttpServletRequest request, Map<Integer, ItemCarrinho> carrinho) {
        request.setAttribute("itens", new ArrayList<>(carrinho.values()));
        request.setAttribute("quantidadeTotal", CarrinhoSessao.quantidadeTotal(carrinho));
        request.setAttribute("valorTotal", CarrinhoSessao.valorTotal(carrinho));
    }
}
