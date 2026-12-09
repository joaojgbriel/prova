package br.edu.ifto.web.filter;

import br.edu.ifto.web.servlet.Redirecionar;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtro de autenticação: protege os recursos da loja.
 *
 * Mapeado no web.xml para: /produtos, /carrinho, /carrinho/*, /checkout e /pedidos.
 * Recursos públicos (/, /login, /assets/*) NÃO passam por este filtro.
 *
 * Com isso, nenhum Servlet precisa repetir a verificação de login.
 */
public class AutenticacaoFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 1. Obtém a sessão SEM criar uma nova (false).
        HttpSession sessao = req.getSession(false);

        // 2. Verifica se existe usuarioLogado na sessão.
        boolean autenticado = sessao != null && sessao.getAttribute("usuarioLogado") != null;

        if (autenticado) {
            // 3. Autenticado: deixa a requisição seguir para o próximo filtro / Servlet.
            chain.doFilter(request, response);
        } else {
            // 4. Não autenticado: redireciona para /login.
            Redirecionar.para(resp, req.getContextPath() + "/login");
        }
    }
}
