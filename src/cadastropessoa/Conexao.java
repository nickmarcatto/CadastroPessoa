package cadastropessoa;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import javax.swing.JOptionPane;

public class Conexao {
    private static final String URL = "jdbc:mysql://localhost:3306/cadastro_pessoa";
    private static final String USER = System.getenv().getOrDefault("MYSQL_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("MYSQL_PASSWORD", "");

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Mantém o comportamento original: cria a base apenas se ainda não existir.
    public static boolean criarBaseDados() {
        String urlServidor = "jdbc:mysql://localhost:3306/?allowMultiQueries=true";
        try (Connection con = DriverManager.getConnection(urlServidor, USER, PASS);
             PreparedStatement ps = con.prepareStatement("SHOW DATABASES LIKE ?")) {
            ps.setString(1, "cadastro_pessoa");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return true;
            }
            // Script fixo do projeto, não contém dados digitados pelo usuário.
            String script = Files.readString(Paths.get("banco_dados.sql"));
            try (Statement st = con.createStatement()) {
                st.execute(script);
                while (st.getMoreResults() || st.getUpdateCount() != -1) { }
            }
            JOptionPane.showMessageDialog(null, "Base de dados criada com sucesso!");
            return true;
        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(null, "Erro ao acessar/criar a base de dados.\n" + ex.getMessage());
            return false;
        }
    }
}
