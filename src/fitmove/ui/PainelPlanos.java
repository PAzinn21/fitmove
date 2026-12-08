package fitmove.ui;

import fitmove.modelo.Plano;
import fitmove.modelo.TipoPlano;
import fitmove.servico.Academia;
import java.awt.BorderLayout;
import javax.swing.*;
import static fitmove.ui.Componentes.*;

final class PainelPlanos extends JPanel {
    private final Academia academia;
    private final PainelFitMove tela;
    private final JComboBox<TipoPlano> tipo = new JComboBox<>(TipoPlano.values());
    private final JTextField preco = new JTextField(12);
    private final JLabel modo = titulo("Novo plano");
    private final JButton excluir = botao("Excluir plano", this::excluir);
    private final Tabela<Plano> tabela = new Tabela<>(new String[]{"Código", "Plano", "Parcelas", "Valor base", "Total"},
            p -> new Object[]{p.getId(), p.getNome(), p.getNumeroParcelas(), moeda(p.getValorBase()), moeda(p.calcularValor())});

    PainelPlanos(Academia academia, PainelFitMove tela) {
        super(new BorderLayout());
        this.academia = academia;
        this.tela = tela;
        JPanel pagina = pagina();
        JPanel form = coluna();
        form.add(modo);
        form.add(Box.createVerticalStrut(7));
        form.add(campos(campo("Tipo de plano", tipo), campo("Valor por parcela ou diária (R$)", preco)));
        form.add(acoes(principal("Salvar plano", this::salvar), botao("Novo plano", this::novo), excluir));
        pagina.add(form, BorderLayout.NORTH);
        pagina.add(rolagem(tabela), BorderLayout.CENTER);
        tabela.aoSelecionar(this::preencher);
        add(pagina);
        preencher();
    }

    private void preencher() {
        Plano plano = tabela.selecionado();
        modo.setText(plano == null ? "Novo plano" : "Editar valor do plano · " + plano.getId());
        tipo.setEnabled(plano == null);
        excluir.setEnabled(plano != null);
        tipo.setSelectedItem(plano == null ? TipoPlano.MENSAL : plano.getTipo());
        preco.setText(plano == null ? "" : plano.getValorBase().toPlainString().replace('.', ','));
    }

    private void novo() {
        tabela.clearSelection();
        preencher();
    }

    private void salvar() {
        Plano plano = tabela.selecionado();
        if (tela.alterar(plano == null ? "Plano cadastrado." : "Preço atualizado para novas matrículas.", () -> {
            if (plano == null) academia.cadastrarPlano(escolha(tipo, "Escolha o tipo de plano."), lerPreco(preco));
            else academia.alterarValorPlano(plano.getId(), lerPreco(preco));
        })) {
            atualizar();
            novo();
        }
    }

    private void excluir() {
        Plano plano = tabela.selecionado();
        if (plano != null && tela.confirmar("Excluir o plano " + plano + "?")
                && tela.alterar("Plano excluído.", () -> academia.removerPlano(plano.getId()))) {
            atualizar();
            novo();
        }
    }

    void atualizar() { tabela.mostrar(academia.listarPlanos()); }
}
