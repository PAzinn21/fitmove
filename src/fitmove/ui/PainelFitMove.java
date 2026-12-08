package fitmove.ui;

import fitmove.aplicacao.SessaoFitMove;
import fitmove.excecao.ErroPersistenciaException;
import fitmove.excecao.RegraNegocioException;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static fitmove.ui.Componentes.*;

public final class PainelFitMove extends JPanel {
    private final SessaoFitMove sessao;
    private final JLabel status = new JLabel("Dados carregados.");
    private final JButton tentar = botao("Tentar salvar", this::salvarPendencia);
    private final JTabbedPane abas = new JTabbedPane();
    private final List<Runnable> atualizacoes = new ArrayList<>();

    public PainelFitMove(SessaoFitMove sessao) {
        super(new BorderLayout());
        this.sessao = sessao;
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEADING, 18, 9));
        topo.setBackground(VERDE);
        JLabel marca = new JLabel("FitMove");
        marca.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 27));
        marca.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Gestão da academia");
        subtitulo.setForeground(new Color(218, 240, 230));
        topo.add(marca);
        topo.add(subtitulo);
        add(topo, BorderLayout.NORTH);

        PainelAlunos alunos = new PainelAlunos(sessao.getAcademia(), this);
        PainelPlanos planos = new PainelPlanos(sessao.getAcademia(), this);
        PainelMatriculas matriculas = new PainelMatriculas(sessao.getAcademia(), this);
        PainelProdutos produtos = new PainelProdutos(sessao.getCaixa(), this);
        PainelVendas vendas = new PainelVendas(sessao.getCaixa(), this);
        aba("Alunos", alunos, alunos::atualizar);
        aba("Planos", planos, planos::atualizar);
        aba("Matrículas e parcelas", matriculas, matriculas::atualizar);
        aba("Produtos", produtos, produtos::atualizar);
        aba("Vendas", vendas, vendas::atualizar);
        abas.addChangeListener(e -> {
            if (!sessao.temPendencia()) mensagem(" ", false);
            atualizarAba();
        });
        add(abas, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(10, 0));
        rodape.setBorder(new EmptyBorder(6, 16, 7, 16));
        rodape.add(status, BorderLayout.CENTER);
        tentar.setVisible(false);
        rodape.add(tentar, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
        atualizarAba();
    }

    private void aba(String nome, JPanel painel, Runnable atualizar) {
        abas.addTab(nome, painel);
        atualizacoes.add(atualizar);
    }

    private void atualizarAba() { atualizacoes.get(abas.getSelectedIndex()).run(); }

    // true indica que a operação foi aplicada em memória, inclusive se a gravação precisar ser repetida.
    boolean alterar(String sucesso, SessaoFitMove.Alteracao operacao) {
        try {
            sessao.alterar(operacao);
            tentar.setVisible(false);
            mensagem(sucesso, false);
        } catch (RegraNegocioException ex) {
            mensagem(ex.getMessage(), true);
            return false;
        } catch (ErroPersistenciaException ex) {
            falhaAoSalvar(ex);
        }
        return true;
    }

    void consultar(SessaoFitMove.Alteracao consulta) {
        try {
            consulta.executar();
        } catch (RegraNegocioException ex) {
            mensagem(ex.getMessage(), true);
        }
    }

    void mensagem(String texto, boolean erro) {
        status.setText(texto);
        status.setToolTipText(texto);
        status.setForeground(erro ? ERRO : VERDE);
    }

    private void falhaAoSalvar(ErroPersistenciaException ex) {
        tentar.setVisible(true);
        mensagem("Alteração em memória. Clique em Tentar salvar. " + ex.getMessage(), true);
    }

    private boolean salvarPendencia() {
        try {
            sessao.salvar();
            tentar.setVisible(false);
            mensagem("Alterações salvas.", false);
            return true;
        } catch (ErroPersistenciaException ex) {
            falhaAoSalvar(ex);
            return false;
        }
    }

    boolean confirmar(String pergunta) {
        Object[] opcoes = {"Excluir", "Cancelar"};
        return JOptionPane.showOptionDialog(this, pergunta, "FitMove", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]) == 0;
    }

    private boolean podeFechar() {
        if (!sessao.temPendencia()) return true;
        Object[] opcoes = {"Tentar salvar e sair", "Voltar", "Descartar e sair"};
        int escolha = JOptionPane.showOptionDialog(this, "Há alterações que ainda precisam ser salvas.",
                "Fechar FitMove", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, opcoes, opcoes[1]);
        return escolha == 2 || (escolha == 0 && salvarPendencia());
    }

    public static void abrirJanela(SessaoFitMove sessao, Runnable aoFechar) {
        PainelFitMove painel = new PainelFitMove(sessao);
        JFrame janela = new JFrame("Academia FitMove");
        janela.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        janela.setContentPane(painel);
        janela.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (painel.podeFechar()) janela.dispose();
            }
            @Override public void windowClosed(WindowEvent e) { aoFechar.run(); }
        });
        Rectangle util = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        janela.setSize(Math.min(1040, util.width), Math.min(735, util.height));
        janela.setMinimumSize(new Dimension(Math.min(785, util.width), Math.min(565, util.height)));
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
