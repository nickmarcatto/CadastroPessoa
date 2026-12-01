package cadastropessoa;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VendaDAO {
    public void finalizarVenda(Venda venda) throws SQLException {
        if (venda.getCliente() == null || venda.getItens().isEmpty()) {
            throw new IllegalArgumentException("Selecione um cliente e adicione pelo menos um item.");
        }
        for (ItemVenda item : venda.getItens()) {
            if (item.getProduto() == null || item.getQuantidade() <= 0 || item.getValorUnitario() == null
                    || item.getValorUnitario().signum() <= 0) {
                throw new IllegalArgumentException("Item inválido.");
            }
        }
        String sqlVenda = "INSERT INTO venda (cliente_id, data_venda) VALUES (?, ?)";
        String sqlItem = "INSERT INTO item_venda (venda_id, produto_id, quantidade, valor_unitario) VALUES (?, ?, ?, ?)";
        String sqlEstoque = "UPDATE produto SET estoque = estoque - ? WHERE id = ? AND estoque >= ?";
        LocalDateTime data = LocalDateTime.now().withNano(0);
        int idVenda;
        try (Connection con = Conexao.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement psVenda = con.prepareStatement(sqlVenda, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psItem = con.prepareStatement(sqlItem);
                 PreparedStatement psEstoque = con.prepareStatement(sqlEstoque)) {
                psVenda.setInt(1, venda.getCliente().getId());
                psVenda.setTimestamp(2, Timestamp.valueOf(data));
                psVenda.executeUpdate();
                try (ResultSet rs = psVenda.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Não foi possível obter o código da venda.");
                    idVenda = rs.getInt(1);
                }
                for (ItemVenda item : venda.getItens()) {
                    // O UPDATE condicional protege o estoque mesmo com vendas simultâneas.
                    psEstoque.setInt(1, item.getQuantidade());
                    psEstoque.setInt(2, item.getProduto().getId());
                    psEstoque.setInt(3, item.getQuantidade());
                    if (psEstoque.executeUpdate() == 0) {
                        throw new SQLException("Estoque insuficiente para " + item.getProduto().getNome()
                                + ". Nenhum item da venda foi gravado.");
                    }
                    psItem.setInt(1, idVenda);
                    psItem.setInt(2, item.getProduto().getId());
                    psItem.setInt(3, item.getQuantidade());
                    psItem.setBigDecimal(4, item.getValorUnitario());
                    psItem.executeUpdate();
                }
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                try { con.rollback(); } catch (SQLException erro) { ex.addSuppressed(erro); }
                throw ex;
            }
        }
        venda.setId(idVenda);
        venda.setDataVenda(data);
    }

    public BigDecimal consultarTotal(int vendaId) throws SQLException {
        String sql = "SELECT SUM(quantidade * valor_unitario) AS total FROM item_venda WHERE venda_id = ?";
        try (Connection con = Conexao.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vendaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal("total") != null) return rs.getBigDecimal("total");
                return BigDecimal.ZERO;
            }
        }
    }
}
