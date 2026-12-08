package fitmove.ui;

import fitmove.modelo.Produto;
import fitmove.modelo.Venda;
import fitmove.servico.Caixa;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import static fitmove.ui.Componentes.*;

final class PainelVendas extends JPanel {
    private final Caixa caixa;
    private final PainelFitMove tela;
    private final JComboBox<Produto> produto = new JComboBox<>();
    private final JTextField data = new JTextField(DATA.format(LocalDate.now()), 10);
    private final List<Produto> itens = new ArrayList<>();
    private final JLabel total = titulo("Total");
    private final Tabela<Produto> carrinho = new Tabela<>(new String[]{"Código", "Produto", "Preço unitário"},
            p -> new Object[]{p.getId(), p.getNome(), moeda(p.getPreco())});
    private final Tabela<Venda> vendas = new Tabela<>(new String[]{"Nº", "Data", "Produtos vendidos", "Total"},
            v -> new Object[]{v.getId(), DATA.format(v.getData()),
                    v.getProdutos().stream().map(Produto::getNome).collect(Collectors.joining(", ")), moeda(v.getValorTotal())});

    PainelVendas(Caixa caixa, PainelFitMove tela) {
        super(new BorderLayout());
        this.caixa = caixa;
        this.tela = tela;
        JPanel pagina = pagina();
        JPanel form = bloco("Nova venda", campos(campo("Produto", produto), campo("Data da venda (dd/mm/aaaa)", data)),
                acoes(botao("Adicionar unidade", this::adicionar), botao("Remover unidade", this::remover)));
        JPanel compra = new JPanel(new BorderLayout(0, 4));
        compra.add(rolagem(carrinho), BorderLayout.CENTER);
        compra.add(acoes(total, principal("Concluir venda", this::vender)), BorderLayout.SOUTH);
        JPanel historico = new JPanel(new BorderLayout(0, 4));
        historico.add(titulo("Vendas registradas"), BorderLayout.NORTH);
        historico.add(rolagem(vendas), BorderLayout.CENTER);
        JSplitPane listas = new JSplitPane(JSplitPane.VERTICAL_SPLIT, compra, historico);
        listas.setBorder(null);
        listas.setResizeWeight(0.5);
        compra.setPreferredSize(new Dimension(640, 180));
        historico.setPreferredSize(new Dimension(640, 170));
        pagina.add(form, BorderLayout.NORTH);
        pagina.add(listas, BorderLayout.CENTER);
        add(pagina);
    }

    void atualizar() {
        opcoes(produto, caixa.listarProdutos());
        vendas.mostrar(caixa.listarVendas());
        atualizarCarrinho();
    }

    private void adicionar() {
        tela.consultar(() -> {
            itens.add(escolha(produto, "Cadastre um produto para vender."));
            atualizarCarrinho();
        });
    }

    private void remover() {
        int linha = carrinho.getSelectedRow();
        if (linha < 0) {
            tela.mensagem("Selecione uma unidade no carrinho.", true);
            return;
        }
        itens.remove(linha);
        atualizarCarrinho();
    }

    private void atualizarCarrinho() {
        carrinho.mostrar(itens);
        tela.consultar(() -> total.setText("Total · " + moeda(caixa.calcularTotal(itens))));
    }

    private void vender() {
        if (tela.alterar("Venda registrada e estoque atualizado.", () -> caixa.registrarVenda(
                lerData(data, "Data da venda"), itens.stream().map(Produto::getId).toList()))) {
            itens.clear();
            atualizar();
        }
    }
}
