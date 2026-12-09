package br.edu.ifto.web.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões JDBC com o PostgreSQL.
 *
 * Lê os dados de acesso de src/main/resources/db.properties (ou das variáveis de ambiente
 * DB_URL, DB_USER e DB_PASSWORD) e entrega uma conexão NOVA a cada chamada.
 *
 * Quem pede a conexão é responsável por fechá-la (try-with-resources nos DAOs).
 * A conexão nunca é guardada na HttpSession nem no ServletContext.
 */
public final class ConnectionFactory {

    private static final Properties CONFIG = carregarConfiguracao();

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                valor("DB_URL", "db.url"),
                valor("DB_USER", "db.usuario"),
                valor("DB_PASSWORD", "db.senha"));
    }

    /** Usa a variável de ambiente se existir; senão, o valor do db.properties. */
    private static String valor(String variavelAmbiente, String chave) {
        String env = System.getenv(variavelAmbiente);
        return (env == null || env.isBlank()) ? CONFIG.getProperty(chave, "") : env;
    }

    private static Properties carregarConfiguracao() {
        Properties props = new Properties();
        try (InputStream in = ConnectionFactory.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Arquivo db.properties não encontrado.");
            }
            props.load(in);

            // Registra o driver. Em aplicações Web isso é necessário porque o
            // DriverManager nem sempre enxerga sozinho os drivers que estão no WEB-INF/lib.
            Class.forName(props.getProperty("db.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Erro ao configurar o banco de dados.", e);
        }
        return props;
    }
}
