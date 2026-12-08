package fitmove.ui;

import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

/** Associa cada linha ao objeto exibido; edições passam pelos formulários e pelos serviços. */
final class Tabela<T> extends JTable {
    private List<T> itens = List.of();

    Tabela(String[] titulos, Function<T, Object[]> colunas) {
        setModel(new AbstractTableModel() {
            @Override public int getRowCount() { return itens.size(); }
            @Override public int getColumnCount() { return titulos.length; }
            @Override public String getColumnName(int coluna) { return titulos[coluna]; }
            @Override public Object getValueAt(int linha, int coluna) {
                return colunas.apply(itens.get(linha))[coluna];
            }
        });
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(25);
        setFillsViewportHeight(true);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setFont(getFont().deriveFont(java.awt.Font.BOLD));
        getTableHeader().setBackground(new java.awt.Color(225, 237, 232));
        if ("Código".equals(titulos[0]) || "Nº".equals(titulos[0])) {
            getColumnModel().getColumn(0).setMaxWidth(72);
        }
    }

    void mostrar(List<T> novos) {
        T anterior = selecionado();
        itens = List.copyOf(novos);
        ((AbstractTableModel) getModel()).fireTableDataChanged();
        if (anterior != null) selecionar(anterior);
    }

    T selecionado() {
        int linha = getSelectedRow();
        return linha < 0 || linha >= itens.size() ? null : itens.get(linha);
    }

    void selecionar(T item) {
        int linha = itens.indexOf(item);
        if (linha >= 0) {
            setRowSelectionInterval(linha, linha);
            scrollRectToVisible(getCellRect(linha, 0, true));
        }
    }

    void aoSelecionar(Runnable acao) {
        getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) acao.run();
        });
    }
}
