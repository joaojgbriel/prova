package br.edu.ifto.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * HttpSessionListener: mantém no ServletContext a quantidade de sessões ativas.
 *
 * sessionCreated   -> uma sessão nova foi criada   -> contador + 1
 * sessionDestroyed -> uma sessão foi invalidada/expirou -> contador - 1
 *
 * O contador é um AtomicInteger: incrementAndGet() e decrementAndGet() são operações
 * atômicas, então dois usuários entrando ao mesmo tempo não "perdem" uma contagem.
 * (Um "int contador++" comum poderia dar valor errado com várias threads.)
 */
@WebListener
public class SessaoListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        int total = contador(event.getSession().getServletContext()).incrementAndGet();
        event.getSession().getServletContext().log("Sessão criada. Sessões ativas: " + total);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        AtomicInteger contador = contador(event.getSession().getServletContext());
        // updateAndGet garante que o valor nunca fique negativo.
        int total = contador.updateAndGet(valor -> valor > 0 ? valor - 1 : 0);
        event.getSession().getServletContext().log("Sessão destruída. Sessões ativas: " + total);
    }

    /** O AtomicInteger é criado pelo AplicacaoListener ao iniciar a aplicação. */
    private AtomicInteger contador(ServletContext contexto) {
        AtomicInteger contador = (AtomicInteger) contexto.getAttribute(AplicacaoListener.SESSOES_ATIVAS);
        if (contador == null) {
            // Segurança extra: se por algum motivo ainda não existir, cria de forma sincronizada.
            synchronized (contexto) {
                contador = (AtomicInteger) contexto.getAttribute(AplicacaoListener.SESSOES_ATIVAS);
                if (contador == null) {
                    contador = new AtomicInteger(0);
                    contexto.setAttribute(AplicacaoListener.SESSOES_ATIVAS, contador);
                }
            }
        }
        return contador;
    }
}
