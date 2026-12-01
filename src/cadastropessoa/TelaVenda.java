package cadastropessoa;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaVenda extends JInternalFrame {
    private final JComboBox<String> cboCliente = new JComboBox<>();
    private final JComboBox<Produto> cboProduto = new JComboBox<>();
    private final JTextField txtQuantidade = new JTextField("1", 8);
    private final JTextField txtValor = new JTextField(10);
    private final JLabel lblEstoque = new JLabel("Estoque: —");
    private final JLabel lblTotal = new JLabel("Total: R$ 0,00");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Produto", "Quantidade", "Valor unitário", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int linha, int coluna) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private final List<ItemVenda> itens = new ArrayList<>();
    private List<PessoaFisica> clientes = new ArrayList<>();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO vendaDAO = new VendaDAO();

    public TelaVenda() {
        super("Vendas", true, true, true, true);
        JPanel painel = new JPanel(new BorderLayout(10, 12));
        painel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel campos = new JPanel(new GridLayout(4, 2, 8, 8));
        campos.add(new JLabel("Cliente (PF):")); campos.add(cboCliente);
        campos.add(new JLabel("Produto:")); campos.add(cboProduto);
        campos.add(new JLabel("Quantidade:")); campos.add(txtQuantidade);
        campos.add(new JLabel("Valor unitário (R$):")); campos.add(txtValor);
        JPanel topo = new JPanel(new BorderLayout(5, 8));
        topo.add(campos, BorderLayout.CENTER);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.add(lblEstoque);
        botao(acoes, "Adicionar item", this::adicionar);
        botao(acoes, "Remover item", this::remover);
        botao(acoes, "Atualizar cadastros", this::atualizarCadastros);
        topo.add(acoes, BorderLayout.SOUTH);
        painel.add(topo, BorderLayout.NORTH);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel rodape = new JPanel(new BorderLayout());
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 20f));
        rodape.add(lblTotal, BorderLayout.WEST);
        JButton finalizar = new JButton("Finalizar venda");
        finalizar.addActionListener(e -> finalizar());
        rodape.add(finalizar, BorderLayout.EAST);
        painel.add(rodape, BorderLayout.SOUTH);
        setContentPane(painel);
        setSize(790, 510);
        setMinimumSize(new Dimension(620, 430));
        cboProduto.addActionListener(e -> selecionarProduto());
        atualizarCadastros();
    }

    private void botao(JPanel painel, String texto, Runnable acao) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> acao.run());
        painel.add(b);
    }

    private void atualizarCadastros() {
        try {
            PessoaFisica anterior = cboCliente.getSelectedIndex() < 0 ? null : clientes.get(cboCliente.getSelectedIndex());
            List<PessoaFisica> novosClientes = new PessoaDAO().listarFisicas();
            List<Produto> produtos = produtoDAO.listar();
            cboCliente.removeAllItems();
            clientes = novosClientes;
            for (PessoaFisica p : clientes) cboCliente.addItem(p.getNome() + " (#" + p.getId() + ")");
            cboCliente.setSelectedIndex(-1);
            if (anterior != null) for (int i = 0; i < clientes.size(); i++)
                if (clientes.get(i).getId().equals(anterior.getId())) cboCliente.setSelectedIndex(i);
            cboProduto.removeAllItems();
            for (Produto p : produtos) cboProduto.addItem(p);
            cboProduto.setSelectedIndex(-1);
            selecionarProduto();
        } catch (SQLException ex) { mensagem(ex.getMessage()); }
    }

    private void selecionarProduto() {
        Produto p = (Produto) cboProduto.getSelectedItem();
        txtValor.setText(p == null ? "" : p.getPreco().toPlainString().replace('.', ','));
        atualizarEstoque(p);
    }

    private long quantidadeNaVenda(int id) {
        long quantidade = 0;
        for (ItemVenda item : itens) if (item.getProduto().getId() == id) quantidade += item.getQuantidade();
        return quantidade;
    }

    private void atualizarEstoque(Produto p) {
        if (p == null) { lblEstoque.setText("Estoque: —"); return; }
        lblEstoque.setText("Disponível: " + Math.max(0, p.getEstoque() - quantidadeNaVenda(p.getId())));
    }

    private void adicionar() {
        Produto p = (Produto) cboProduto.getSelectedItem();
        try {
            if (p == null) throw new IllegalArgumentException("Selecione um produto.");
            int quantidade;
            try { quantidade = Integer.parseInt(txtQuantidade.getText().trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Informe uma quantidade inteira positiva."); }
            if (quantidade <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            BigDecimal valor = Valores.lerPreco(txtValor.getText());
            int estoque = produtoDAO.consultarEstoque(p.getId());
            p.setEstoque(estoque);
            atualizarEstoque(p);
            if (quantidadeNaVenda(p.getId()) + quantidade > estoque)
                throw new IllegalArgumentException("Estoque insuficiente para " + p.getNome() + ". Disponível: "
                        + Math.max(0, estoque - quantidadeNaVenda(p.getId())) + ".");
            ItemVenda item = new ItemVenda(p, quantidade, valor);
            itens.add(item);
            modelo.addRow(new Object[]{p.getNome(), quantidade, Valores.moeda(valor), Valores.moeda(item.getSubtotal())});
            atualizarTotal();
            atualizarEstoque(p);
            txtQuantidade.setText("1");
        } catch (SQLException | IllegalArgumentException ex) { mensagem(ex.getMessage()); }
    }

    private void remover() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { mensagem("Selecione um item para remover."); return; }
        itens.remove(linha);
        modelo.removeRow(linha);
        atualizarTotal();
        atualizarEstoque((Produto) cboProduto.getSelectedItem());
    }

    private void atualizarTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemVenda item : itens) total = total.add(item.getSubtotal());
        lblTotal.setText("Total: " + Valores.moeda(total));
    }

    private void finalizar() {
        if (cboCliente.getSelectedIndex() < 0 || itens.isEmpty()) {
            mensagem("Selecione um cliente e adicione pelo menos um item."); return;
        }
        Venda venda = new Venda(clientes.get(cboCliente.getSelectedIndex()));
        venda.getItens().addAll(itens);
        try { vendaDAO.finalizarVenda(venda); }
        catch (SQLException | IllegalArgumentException ex) { mensagem("Venda não finalizada: " + ex.getMessage()); return; }
        mensagem("Venda #" + venda.getId() + " finalizada com sucesso!\nTotal: " + Valores.moeda(venda.getTotal()));
        itens.clear(); modelo.setRowCount(0); atualizarTotal();
        cboCliente.setSelectedIndex(-1);
        txtQuantidade.setText("1");
        atualizarCadastros();
    }

    private void mensagem(String texto) { JOptionPane.showMessageDialog(this, texto); }
}
