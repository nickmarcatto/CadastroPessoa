package cadastropessoa;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaCadProduto extends JInternalFrame {
    private final JTextField txtNome = new JTextField(28);
    private final JTextField txtPreco = new JTextField(12);
    private final JTextField txtEstoque = new JTextField(12);
    private final JComboBox<String> cboFornecedor = new JComboBox<>();
    private final JLabel lblRegistro = new JLabel("Novo produto");
    private final ProdutoDAO dao = new ProdutoDAO();
    private List<PessoaJuridica> fornecedores = new ArrayList<>();
    private List<Produto> produtos = new ArrayList<>();
    private int idAtual = 0;

    public TelaCadProduto() {
        super("Cadastro de Produtos", true, true, true, true);
        JPanel painel = new JPanel(new BorderLayout(8, 14));
        painel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel campos = new JPanel(new GridLayout(4, 2, 10, 10));
        campos.add(new JLabel("Nome:")); campos.add(txtNome);
        campos.add(new JLabel("Preço (R$):")); campos.add(txtPreco);
        campos.add(new JLabel("Estoque:")); campos.add(txtEstoque);
        campos.add(new JLabel("Fornecedor (PJ):")); campos.add(cboFornecedor);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        botao(botoes, "◀", () -> navegar(-1));
        botao(botoes, "▶", () -> navegar(1));
        botao(botoes, "Novo", this::novo);
        botao(botoes, "Gravar", this::gravar);
        botao(botoes, "Excluir", this::excluir);
        botao(botoes, "Listar", this::listar);
        painel.add(lblRegistro, BorderLayout.NORTH);
        painel.add(campos, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        setContentPane(painel);
        setSize(620, 310);
        setMinimumSize(new Dimension(540, 280));
        novo();
    }

    private void botao(JPanel painel, String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> acao.run());
        painel.add(botao);
    }

    private void carregarFornecedores() throws SQLException {
        fornecedores = new PessoaDAO().listarJuridicas();
        cboFornecedor.removeAllItems();
        for (PessoaJuridica p : fornecedores) cboFornecedor.addItem(p.getNome() + " (#" + p.getId() + ")");
        cboFornecedor.setSelectedIndex(-1);
    }

    private void limpar() {
        idAtual = 0;
        lblRegistro.setText("Novo produto");
        txtNome.setText(""); txtPreco.setText(""); txtEstoque.setText("0");
        cboFornecedor.setSelectedIndex(-1);
    }

    private void novo() {
        try { carregarFornecedores(); limpar(); }
        catch (SQLException ex) { mensagem(ex.getMessage()); }
    }

    private void exibir(Produto p) throws SQLException {
        carregarFornecedores();
        idAtual = p.getId();
        lblRegistro.setText("Editando produto #" + idAtual);
        txtNome.setText(p.getNome());
        txtPreco.setText(p.getPreco().toPlainString().replace('.', ','));
        txtEstoque.setText(String.valueOf(p.getEstoque()));
        for (int i = 0; i < fornecedores.size(); i++) {
            if (fornecedores.get(i).getId().equals(p.getFornecedor().getId())) {
                cboFornecedor.setSelectedIndex(i);
                break;
            }
        }
    }

    private void navegar(int direcao) {
        try {
            produtos = dao.listar();
            if (produtos.isEmpty()) { limpar(); mensagem("Nenhum produto cadastrado."); return; }
            int posicao = -1;
            for (int i = 0; i < produtos.size(); i++) if (produtos.get(i).getId() == idAtual) posicao = i;
            int destino = posicao == -1 ? (direcao > 0 ? 0 : produtos.size() - 1) : posicao + direcao;
            if (destino < 0 || destino >= produtos.size()) { mensagem("Não há mais produtos nesta direção."); return; }
            exibir(produtos.get(destino));
        } catch (SQLException ex) { mensagem(ex.getMessage()); }
    }

    private void gravar() {
        try {
            String nome = txtNome.getText().trim();
            if (nome.isEmpty() || nome.length() > 100 || cboFornecedor.getSelectedIndex() < 0)
                throw new IllegalArgumentException("Informe um nome de até 100 caracteres e selecione um fornecedor.");
            BigDecimal preco = Valores.lerPreco(txtPreco.getText());
            int estoque;
            try { estoque = Integer.parseInt(txtEstoque.getText().trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Informe um estoque inteiro válido."); }
            if (estoque < 0) throw new IllegalArgumentException("O estoque não pode ser negativo.");
            Produto produto = new Produto(nome, preco, estoque, fornecedores.get(cboFornecedor.getSelectedIndex()));
            produto.setId(idAtual);
            if (idAtual == 0) { dao.inserir(produto); mensagem("Produto cadastrado com sucesso!"); }
            else { dao.atualizar(produto); mensagem("Produto atualizado com sucesso!"); }
            limpar();
        } catch (SQLException | IllegalArgumentException ex) { mensagem(ex.getMessage()); }
    }

    private void excluir() {
        if (idAtual == 0) { mensagem("Selecione um produto para excluir."); return; }
        if (JOptionPane.showConfirmDialog(this, "Deseja excluir o produto selecionado?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.excluir(idAtual); limpar(); mensagem("Produto excluído com sucesso!"); }
        catch (SQLException ex) { mensagem(ex.getMessage()); }
    }

    private void listar() {
        try {
            produtos = dao.listar();
            DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Nome", "Preço", "Estoque", "Fornecedor"}, 0) {
                @Override public boolean isCellEditable(int linha, int coluna) { return false; }
            };
            for (Produto p : produtos) modelo.addRow(new Object[]{p.getId(), p.getNome(), Valores.moeda(p.getPreco()),
                    p.getEstoque(), p.getFornecedor().getNome()});
            JTable tabela = new JTable(modelo);
            tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane rolagem = new JScrollPane(tabela);
            rolagem.setPreferredSize(new Dimension(680, 260));
            if (JOptionPane.showOptionDialog(this, rolagem, "Produtos cadastrados", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, new String[]{"Editar selecionado", "Fechar"}, "Fechar") == 0) {
                if (tabela.getSelectedRow() < 0) mensagem("Selecione um produto na lista.");
                else exibir(produtos.get(tabela.getSelectedRow()));
            }
        } catch (SQLException ex) { mensagem(ex.getMessage()); }
    }

    private void mensagem(String texto) { JOptionPane.showMessageDialog(this, texto); }
}
