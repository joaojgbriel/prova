package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.Usuario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * DAO de pedidos: grava o pedido e os seus itens no PostgreSQL.
 *
 * O pedido e os itens são gravados em UMA ÚNICA TRANSAÇÃO JDBC:
 * ou tudo é gravado (commit), ou nada é gravado (rollback).
 */
public class PedidoDAO {

    /** Fuso usado para registrar a data/hora do pedido. */
    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    /**
     * Grava o pedido e os itens do carrinho.
     *
     * @return o id do pedido gerado pelo banco
     * @throws SQLException se algo der errado (nesse caso já foi feito rollback)
     */
    public int salvar(Usuario usuario, Collection<ItemCarrinho> itens) throws SQLException {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O carrinho está vazio.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho item : itens) {
            total = total.add(item.getSubtotal());
        }

        String sqlPedido = "INSERT INTO pedido (usuario_id, data_hora, total) VALUES (?, ?, ?)";
        String sqlItem = "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection()) {

            // 1. Desliga o auto-commit: a partir daqui, nada é confirmado até chamarmos commit().
            conn.setAutoCommit(false);

            try {
                // 2. Grava o pedido e recupera o id gerado (SERIAL).
                int pedidoId;
                try (PreparedStatement stmt = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, usuario.getId());
                    stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now(FUSO)));
                    stmt.setBigDecimal(3, total);
                    stmt.executeUpdate();

                    try (ResultSet chaves = stmt.getGeneratedKeys()) {
                        if (!chaves.next()) {
                            throw new SQLException("O banco não devolveu o id do pedido.");
                        }
                        pedidoId = chaves.getInt(1);
                    }
                }

                // 3. Grava os itens do pedido (todos de uma vez com executeBatch).
                try (PreparedStatement stmt = conn.prepareStatement(sqlItem)) {
                    for (ItemCarrinho item : itens) {
                        stmt.setInt(1, pedidoId);
                        stmt.setInt(2, item.getProduto().getId());
                        stmt.setInt(3, item.getQuantidade());
                        stmt.setBigDecimal(4, item.getProduto().getPreco());
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }

                // 4. Deu tudo certo: confirma pedido + itens juntos.
                conn.commit();
                return pedidoId;

            } catch (SQLException | RuntimeException e) {
                // 5. Deu erro: desfaz tudo o que foi feito nesta transação.
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** Lista os pedidos de um usuário, do mais recente para o mais antigo. */
    public List<Pedido> listarPorUsuario(int usuarioId) {
        String sql = "SELECT p.id, p.data_hora, p.total, COALESCE(SUM(i.quantidade), 0) AS qtd "
                + "FROM pedido p LEFT JOIN pedido_item i ON i.pedido_id = p.id "
                + "WHERE p.usuario_id = ? "
                + "GROUP BY p.id, p.data_hora, p.total "
                + "ORDER BY p.id DESC";
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp dataHora = rs.getTimestamp("data_hora");
                    pedidos.add(new Pedido(
                            rs.getInt("id"),
                            dataHora == null ? null : dataHora.toLocalDateTime(),
                            rs.getBigDecimal("total"),
                            rs.getInt("qtd")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos.", e);
        }
        return pedidos;
    }
}
