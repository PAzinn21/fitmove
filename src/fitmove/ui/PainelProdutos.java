package fitmove.ui;

import fitmove.excecao.RegraNegocioException;
import fitmove.modelo.Produto;
import fitmove.servico.Caixa;
import java.awt.BorderLayout;
import javax.swing.*;
import static fitmove.ui.Componentes.*;

final class PainelProdutos extends JPanel {
    private final Caixa caixa;
    private final PainelFitMove tela;
    private final JTextField nome = new JTextField(18);
    private final JTextField preco = new JTextField(10);
    private final JTextField estoque = new JTextField(8);
    private final Tabela<Produto> tabela = new Tabela<>(new String[]{"Código", "Produto", "Preço unitário", "Estoque"},
            p -> new Object[]{p.getId(), p.getNome(), moeda(p.getPreco()), p.getEstoque()});

    PainelProdutos(Caixa caixa, PainelFitMove tela) {
        super(new BorderLayout());
        this.caixa = caixa;
        this.tela = tela;
        JPanel pagina = pagina();
        pagina.add(bloco("Novo produto", campos(campo("Nome do produto", nome), campo("Preço unitário (R$)", preco),
                campo("Estoque inicial", estoque)), acoes(principal("Cadastrar produto", this::cadastrar))), BorderLayout.NORTH);
        pagina.add(rolagem(tabela), BorderLayout.CENTER);
        add(pagina);
    }

    private void cadastrar() {
        if (tela.alterar("Produto cadastrado.", () -> {
            int quantidade;
            try {
                quantidade = Integer.parseInt(estoque.getText().strip());
            } catch (NumberFormatException ex) {
                throw new RegraNegocioException("Informe um número inteiro para o estoque.");
            }
            caixa.cadastrarProduto(nome.getText(), lerPreco(preco), quantidade);
        })) {
            nome.setText("");
            preco.setText("");
            estoque.setText("");
            atualizar();
        }
    }

    void atualizar() { tabela.mostrar(caixa.listarProdutos()); }
}
