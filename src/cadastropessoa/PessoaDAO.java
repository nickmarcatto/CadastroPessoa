package cadastropessoa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class PessoaDAO {
    public boolean inserir(Pessoa p) { return gravar(p, true); }
    public boolean atualizar(Pessoa p) { return gravar(p, false); }

    private boolean gravar(Pessoa p, boolean novo) {
        String sql = novo ? "INSERT INTO pessoa(nome, endereco, email) VALUES (?, ?, ?)"
                : "UPDATE pessoa SET nome = ?, endereco = ?, email = ? WHERE id = ?";
        try (Connection con = Conexao.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getNome());
                ps.setString(2, p.getEndereco());
                ps.setString(3, p.getEmail());
                if (!novo) ps.setInt(4, p.getId());
                ps.executeUpdate();
                if (novo) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Código da pessoa não encontrado.");
                        p.setId(rs.getInt(1));
                    }
                }
                if (p instanceof PessoaFisica pf) {
                    String sqlPF = novo ? "INSERT INTO pessoa_fisica(cpf, pessoa_id) VALUES (?, ?)"
                            : "UPDATE pessoa_fisica SET cpf = ? WHERE pessoa_id = ?";
                    try (PreparedStatement sub = con.prepareStatement(sqlPF)) {
                        sub.setString(1, pf.getCpf());
                        sub.setInt(2, p.getId());
                        sub.executeUpdate();
                    }
                } else if (p instanceof PessoaJuridica pj) {
                    String sqlPJ = novo ? "INSERT INTO pessoa_juridica(cnpj, nome_fantasia, pessoa_id) VALUES (?, ?, ?)"
                            : "UPDATE pessoa_juridica SET cnpj = ?, nome_fantasia = ? WHERE pessoa_id = ?";
                    try (PreparedStatement sub = con.prepareStatement(sqlPJ)) {
                        sub.setString(1, pj.getCnpj());
                        sub.setString(2, pj.getNomeFantasia());
                        sub.setInt(3, p.getId());
                        sub.executeUpdate();
                    }
                } else throw new SQLException("Tipo de pessoa inválido.");
                con.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                try { con.rollback(); } catch (SQLException erro) { ex.addSuppressed(erro); }
                throw ex;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Erro ao gravar pessoa: " + ex.getMessage());
            return false;
        }
    }

    public boolean excluir(Pessoa p) {
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pessoa WHERE id = ?")) {
            ps.setInt(1, p.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("Pessoa não encontrada.");
            return true;
        } catch (SQLException ex) {
            String mensagem = ex.getErrorCode() == 1451
                    ? (p instanceof PessoaJuridica ? "Não é possível excluir: fornecedor possui produtos."
                    : "Não é possível excluir: cliente possui vendas.")
                    : "Erro ao excluir pessoa: " + ex.getMessage();
            JOptionPane.showMessageDialog(null, mensagem);
            return false;
        }
    }

    public List<Pessoa> listar() {
        try { return consultarPessoas(); }
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Erro ao buscar pessoas: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    private List<Pessoa> consultarPessoas() throws SQLException {
        String sql = "SELECT p.*, pf.cpf, pj.cnpj, pj.nome_fantasia FROM pessoa p "
                + "LEFT JOIN pessoa_fisica pf ON p.id = pf.pessoa_id "
                + "LEFT JOIN pessoa_juridica pj ON p.id = pj.pessoa_id ORDER BY p.id";
        List<Pessoa> pessoas = new ArrayList<>();
        try (Connection con = Conexao.getConexao(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pessoa p;
                if (rs.getString("cpf") != null) {
                    p = new PessoaFisica(rs.getString("nome"), rs.getString("endereco"),
                            rs.getString("email"), rs.getString("cpf"));
                } else if (rs.getString("cnpj") != null) {
                    p = new PessoaJuridica(rs.getString("nome"), rs.getString("endereco"),
                            rs.getString("email"), rs.getString("cnpj"), rs.getString("nome_fantasia"));
                } else continue;
                p.setId(rs.getInt("id"));
                pessoas.add(p);
            }
        }
        return pessoas;
    }

    public List<PessoaJuridica> listarJuridicas() throws SQLException {
        List<PessoaJuridica> lista = new ArrayList<>();
        for (Pessoa p : consultarPessoas()) if (p instanceof PessoaJuridica pj) lista.add(pj);
        return lista;
    }

    public List<PessoaFisica> listarFisicas() throws SQLException {
        List<PessoaFisica> lista = new ArrayList<>();
        for (Pessoa p : consultarPessoas()) if (p instanceof PessoaFisica pf) lista.add(pf);
        return lista;
    }
}
