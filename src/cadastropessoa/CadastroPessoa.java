package cadastropessoa;

import javax.swing.SwingUtilities;

public class CadastroPessoa {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (Conexao.criarBaseDados()) new TelaPrincipal().setVisible(true);
        });
    }
}
