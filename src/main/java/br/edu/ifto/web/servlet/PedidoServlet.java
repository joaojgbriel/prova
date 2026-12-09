package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.PedidoDAO;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;

/**
 * Recurso: /pedidos
 *
 * POST /pedidos -> confirma o pedido: grava pedido + itens no banco (uma transação) e limpa o carrinho
 * GET  /pedidos -> mostra a confirmação e a lista de pedidos do usuário logado
 */
@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Usuário autenticado (o AutenticacaoFilter já garantiu que ele existe).
        HttpSession sessao = request.getSession(false);
        Usuario usuario = (Usuario) sessao.getAttribute(LoginServlet.USUARIO_LOGADO);

        // 2. Itens do carrinho.
        Map<Integer, ItemCarrinho> carrinho = CarrinhoSessao.obterExistente(request);
        if (carrinho == null || carrinho.isEmpty()) {
            Redirecionar.para(response, request.getContextPath() + "/carrinho");
            return;
        }

        try {
            // 3 e 4. Grava o pedido e os itens em uma única transação (commit ou rollback no DAO).
            int pedidoId = pedidoDAO.salvar(usuario, new ArrayList<>(carrinho.values()));

            // 5. Só limpa o carrinho DEPOIS que a gravação deu certo.
            sessao.removeAttribute(CarrinhoSessao.ATRIBUTO);

            // 6. Confirmação (POST-Redirect-GET: F5 na confirmação não grava o pedido de novo).
            Redirecionar.para(response, request.getContextPath() + "/pedidos?confirmado=" + pedidoId);

        } catch (SQLException | RuntimeException e) {
            // Erro: o DAO já fez rollback. O carrinho NÃO foi removido, continua na sessão.
            log("Erro ao gravar pedido", e);
            request.setAttribute("erro", "Não foi possível finalizar o pedido. Seu carrinho foi mantido, tente novamente.");
            CheckoutServlet.prepararDados(request, carrinho);
            request.getRequestDispatcher(CheckoutServlet.PAGINA_CHECKOUT).forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = (Usuario) request.getSession(false).getAttribute(LoginServlet.USUARIO_LOGADO);

        // Número do pedido recém-confirmado (vem do redirect do POST).
        request.setAttribute("confirmado", request.getParameter("confirmado"));
        request.setAttribute("pedidos", pedidoDAO.listarPorUsuario(usuario.getId()));
        request.setAttribute("quantidadeTotal",
                CarrinhoSessao.quantidadeTotal(CarrinhoSessao.obterExistente(request)));

        request.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(request, response);
    }
}
