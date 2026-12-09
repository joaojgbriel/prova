package br.edu.ifto.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * Primeiro filtro da cadeia: configura UTF-8 na requisição e na resposta.
 *
 * Assim nenhum Servlet precisa chamar request.setCharacterEncoding("UTF-8"),
 * e acentos digitados em formulários chegam corretos.
 *
 * Mapeado no web.xml para /* (todas as URLs), ANTES do AutenticacaoFilter.
 */
public class EncodingFilter implements Filter {

    private static final String UTF8 = "UTF-8";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Precisa ser feito antes de qualquer getParameter(), por isso este filtro vem primeiro.
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding(UTF8);
        }
        response.setCharacterEncoding(UTF8);

        chain.doFilter(request, response);
    }
}
