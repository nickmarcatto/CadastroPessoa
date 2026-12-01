package cadastropessoa;

import java.math.BigDecimal;

// Teste simples, executável sem MySQL ou bibliotecas de testes.
public class TesteModelos {
    public static void main(String[] args) {
        PessoaJuridica fornecedor = new PessoaJuridica("Fornecedor", "Rua A", "f@teste.com", "123", "Loja");
        PessoaFisica cliente = new PessoaFisica("Cliente", "Rua B", "c@teste.com", "123");
        Produto produto = new Produto("Caderno", new BigDecimal("12.90"), 10, fornecedor);
        Venda venda = new Venda(cliente);
        venda.getItens().add(new ItemVenda(produto, 2, produto.getPreco()));
        venda.getItens().add(new ItemVenda(produto, 3, new BigDecimal("10.00")));
        conferir(venda.getTotal().compareTo(new BigDecimal("55.80")) == 0, "Total da venda");
        produto.setPreco(new BigDecimal("20.00"));
        conferir(venda.getTotal().compareTo(new BigDecimal("55.80")) == 0, "Preservação do preço histórico");
        venda.getItens().remove(1);
        conferir(venda.getTotal().compareTo(new BigDecimal("25.80")) == 0, "Total após remoção");
        conferir(Valores.lerPreco("12,90").compareTo(new BigDecimal("12.90")) == 0, "Preço com vírgula");
        for (String invalido : new String[]{"", "0", "-1", "abc", "0,001", "100000000"}) {
            boolean rejeitado = false;
            try { Valores.lerPreco(invalido); } catch (IllegalArgumentException ex) { rejeitado = true; }
            conferir(rejeitado, "Preço inválido: " + invalido);
        }
        System.out.println("OK: 10 verificações de modelos e valores.");
    }
    private static void conferir(boolean condicao, String teste) {
        if (!condicao) throw new AssertionError(teste);
    }
}
