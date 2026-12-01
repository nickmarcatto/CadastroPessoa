package cadastropessoa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {
    private static final String CONSULTA = "SELECT pr.id, pr.nome, pr.preco, pr.estoque, "
            + "p.id AS fornecedor_id, p.nome AS fornecedor_nome, p.endereco, p.email, "
            + "pj.cnpj, pj.nome_fantasia FROM produto pr "
            + "JOIN pessoa_juridica pj ON pr.fornecedor_id = pj.pessoa_id "
            + "JOIN pessoa p ON p.id = pj.pessoa_id";

    private void preencher(PreparedStatement ps, Produto produto) throws SQLException {
        ps.setString(1, produto.getNome());
        ps.setBigDecimal(2, produto.getPreco());
        ps.setInt(3, produto.getEstoque());
        ps.setInt(4, produto.getFornecedor().getId());
    }

    public void inserir(Produto produto) throws SQLException {
        String sql = "INSERT INTO produto (nome, preco, estoque, fornecedor_id) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, produto);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) produto.setId(rs.getInt(1));
            }
        }
    }

    public void atualizar(Produto produto) throws SQLException {
        String sql = "UPDATE produto SET nome = ?, preco = ?, estoque = ?, fornecedor_id = ? WHERE id = ?";
        try (Connection con = Conexao.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, produto);
            ps.setInt(5, produto.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("Produto não encontrado.");
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM produto WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Produto não encontrado.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new SQLException("Não é possível excluir: o produto já foi vendido.", ex);
            }
            throw ex;
        }
    }

    public List<Produto> listar() throws SQLException {
        List<Produto> produtos = new ArrayList<>();
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(CONSULTA + " ORDER BY pr.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PessoaJuridica fornecedor = new PessoaJuridica(rs.getString("fornecedor_nome"),
                        rs.getString("endereco"), rs.getString("email"), rs.getString("cnpj"),
                        rs.getString("nome_fantasia"));
                fornecedor.setId(rs.getInt("fornecedor_id"));
                Produto produto = new Produto(rs.getString("nome"), rs.getBigDecimal("preco"),
                        rs.getInt("estoque"), fornecedor);
                produto.setId(rs.getInt("id"));
                produtos.add(produto);
            }
        }
        return produtos;
    }

    public int consultarEstoque(int id) throws SQLException {
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT estoque FROM produto WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("estoque");
                throw new SQLException("Produto não encontrado.");
            }
        }
    }
}
