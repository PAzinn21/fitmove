package fitmove.ui;

import fitmove.excecao.RegraNegocioException;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

final class Componentes {
    static final Color VERDE = new Color(17, 76, 65);
    static final Color TEXTO = new Color(26, 44, 40);
    static final Color ERRO = new Color(145, 40, 38);
    static final Locale BR = Locale.forLanguageTag("pt-BR");
    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu", BR)
            .withResolverStyle(ResolverStyle.STRICT);

    private Componentes() {}

    static JPanel coluna() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        return painel;
    }

    static JPanel pagina() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(14, 16, 12, 16));
        return painel;
    }

    static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 17f));
        label.setForeground(TEXTO);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static JPanel campo(String rotulo, JComponent entrada) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        JLabel label = new JLabel(rotulo);
        label.setLabelFor(entrada);
        entrada.getAccessibleContext().setAccessibleName(rotulo);
        painel.add(label, BorderLayout.NORTH);
        painel.add(entrada, BorderLayout.CENTER);
        return painel;
    }

    static JPanel campos(JComponent... itens) {
        JPanel painel = new JPanel(new GridLayout(1, itens.length, 10, 0));
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JComponent item : itens) painel.add(item);
        return painel;
    }

    static JPanel acoes(JComponent... itens) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 3));
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JComponent item : itens) painel.add(item);
        return painel;
    }

    static JPanel bloco(String cabecalho, JComponent... linhas) {
        JPanel painel = coluna();
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.add(titulo(cabecalho));
        for (JComponent linha : linhas) {
            painel.add(Box.createVerticalStrut(6));
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            painel.add(linha);
        }
        return painel;
    }

    static JButton botao(String texto, Runnable aoClicar) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> aoClicar.run());
        return botao;
    }

    static JButton principal(String texto, Runnable aoClicar) {
        JButton botao = botao(texto, aoClicar);
        botao.setOpaque(true);
        botao.setBackground(VERDE);
        botao.setForeground(Color.WHITE);
        return botao;
    }

    static JScrollPane rolagem(JComponent item) {
        JScrollPane barra = new JScrollPane(item);
        if (item instanceof JTable tabela) barra.setColumnHeaderView(tabela.getTableHeader());
        barra.setMinimumSize(new Dimension(100, 65));
        return barra;
    }

    static LocalDate lerData(JTextField campo, String rotulo) throws RegraNegocioException {
        try {
            return LocalDate.parse(campo.getText().strip(), DATA);
        } catch (DateTimeParseException ex) {
            throw new RegraNegocioException(rotulo + ": use uma data válida no formato dd/mm/aaaa.");
        }
    }

    static BigDecimal lerPreco(JTextField campo) throws RegraNegocioException {
        String entrada = campo.getText().strip();
        if (!entrada.matches("[+-]?[0-9]+([,.][0-9]+)?")) {
            throw new RegraNegocioException("Informe um valor como 90,00, sem separador de milhar.");
        }
        return new BigDecimal(entrada.replace(',', '.'));
    }

    static String moeda(BigDecimal valor) { return NumberFormat.getCurrencyInstance(BR).format(valor); }

    static <T> void opcoes(JComboBox<T> combo, List<T> itens) {
        Object anterior = combo.getSelectedItem();
        combo.removeAllItems();
        for (T item : itens) combo.addItem(item);
        if (anterior != null && itens.contains(anterior)) combo.setSelectedItem(anterior);
    }

    static <T> T escolha(JComboBox<T> combo, String aviso) throws RegraNegocioException {
        int indice = combo.getSelectedIndex();
        if (indice < 0) throw new RegraNegocioException(aviso);
        return combo.getItemAt(indice);
    }
}
