package br.edu.ifto.web.listener;

import br.edu.ifto.web.dao.ConnectionFactory;
import br.edu.ifto.web.dao.PedidoDAO;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ServletContextListener: roda UMA VEZ quando a aplicação inicia.
 *
 * 1. Registra no ServletContext a data/hora de inicialização (atributo "inicioAplicacao").
 * 2. Cria o contador de sessões ativas (atributo "sessoesAtivas"), usado pelo SessaoListener.
 * 3. Testa a conexão com o PostgreSQL.
 * 4. Cria as tabelas (schema.sql) e, na primeira execução, os dados iniciais (data.sql).
 */
@WebListener
public class AplicacaoListener implements ServletContextListener {

    public static final String INICIO_APLICACAO = "inicioAplicacao";
    public static final String SESSOES_ATIVAS = "sessoesAtivas";

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext contexto = event.getServletContext();

        // 1. Data/hora de inicialização (fica disponível na JSP como ${applicationScope.inicioAplicacao}).
        contexto.setAttribute(INICIO_APLICACAO, LocalDateTime.now(PedidoDAO.FUSO).format(FORMATO));

        // 2. Contador de sessões. AtomicInteger é seguro quando várias sessões
        //    são criadas/destruídas ao mesmo tempo (concorrência).
        contexto.setAttribute(SESSOES_ATIVAS, new AtomicInteger(0));

        // 3 e 4. Abre uma conexão só para testar e preparar o banco, e fecha logo em seguida.
        //        A conexão NÃO é guardada no ServletContext.
        try (Connection conn = ConnectionFactory.getConnection()) {
            if (!conn.isValid(5)) {
                throw new SQLException("A conexão com o PostgreSQL não respondeu.");
            }
            contexto.log("Conexão com o PostgreSQL OK: " + conn.getMetaData().getURL());

            executarScript(conn, "schema.sql");
            if (tabelaVazia(conn, "produto")) {
                executarScript(conn, "data.sql");
                contexto.log("Banco populado com os dados iniciais.");
            }
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Não foi possível conectar/preparar o PostgreSQL.", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        event.getServletContext().log("Aplicação finalizada.");
    }

    private boolean tabelaVazia(Connection conn, String tabela) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    /** Lê um arquivo .sql de src/main/resources e executa cada comando separado por ";". */
    private void executarScript(Connection conn, String arquivo) throws IOException, SQLException {
        String conteudo;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(arquivo)) {
            if (in == null) {
                throw new IOException("Arquivo " + arquivo + " não encontrado.");
            }
            conteudo = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        // Remove as linhas de comentário (que começam com --).
        StringBuilder semComentarios = new StringBuilder();
        for (String linha : conteudo.split("\\R")) {
            if (!linha.trim().startsWith("--")) {
                semComentarios.append(linha).append('\n');
            }
        }

        try (Statement stmt = conn.createStatement()) {
            for (String comando : semComentarios.toString().split(";")) {
                if (!comando.isBlank()) {
                    stmt.execute(comando.trim());
                }
            }
        }
    }
}
