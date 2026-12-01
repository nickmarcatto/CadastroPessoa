package cadastropessoa;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

// Conversão e formatação de valores monetários usados nas duas telas.
public final class Valores {
    private Valores() { }

    public static BigDecimal lerPreco(String texto) {
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(',', '.'))
                    .setScale(2, RoundingMode.UNNECESSARY);
            if (valor.signum() <= 0 || valor.compareTo(new BigDecimal("99999999.99")) > 0)
                throw new NumberFormatException();
            return valor;
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException("Informe um valor positivo com até duas casas decimais.");
        }
    }

    public static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }
}
