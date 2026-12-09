package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Pedido gravado no banco (tabela "pedido").
 * Usado para mostrar a confirmação e a lista "Meus pedidos".
 */
public class Pedido implements Serializable {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final int id;
    private final LocalDateTime dataHora;
    private final BigDecimal total;
    private final int quantidadeItens;

    public Pedido(int id, LocalDateTime dataHora, BigDecimal total, int quantidadeItens) {
        this.id = id;
        this.dataHora = dataHora;
        this.total = total;
        this.quantidadeItens = quantidadeItens;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /** Data já formatada para a JSP: ${pedido.dataHoraFormatada} */
    public String getDataHoraFormatada() {
        return dataHora == null ? "" : dataHora.format(FORMATO);
    }

    public BigDecimal getTotal() {
        return total;
    }

    /** Soma das quantidades dos itens do pedido. */
    public int getQuantidadeItens() {
        return quantidadeItens;
    }
}
