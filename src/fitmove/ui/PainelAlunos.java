package fitmove.ui;

import fitmove.modelo.Aluno;
import fitmove.servico.Academia;
import java.awt.BorderLayout;
import javax.swing.*;
import static fitmove.ui.Componentes.*;

final class PainelAlunos extends JPanel {
    private final Academia academia;
    private final PainelFitMove tela;
    private final JTextField nome = new JTextField(16);
    private final JTextField cpf = new JTextField(12);
    private final JTextField telefone = new JTextField(12);
    private final JTextField nascimento = new JTextField(10);
    private final JTextField busca = new JTextField(18);
    private final JLabel modo = titulo("Novo aluno");
    private final JButton excluir = botao("Excluir aluno", this::excluir);
    private final Tabela<Aluno> tabela = new Tabela<>(
            new String[]{"Código", "Nome", "CPF", "Telefone", "Nascimento"},
            a -> new Object[]{a.getId(), a.getNome(), a.getCpf(), a.getTelefone(), DATA.format(a.getNascimento())});
    private String filtro = "";

    PainelAlunos(Academia academia, PainelFitMove tela) {
        super(new BorderLayout());
        this.academia = academia;
        this.tela = tela;
        JPanel pagina = pagina();
        JPanel formulario = coluna();
        formulario.add(modo);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(campos(campo("Nome", nome), campo("CPF", cpf), campo("Telefone com DDD", telefone),
                campo("Nascimento (dd/mm/aaaa)", nascimento)));
        formulario.add(acoes(principal("Salvar aluno", this::salvar), botao("Novo aluno", this::novo), excluir));
        JPanel lista = new JPanel(new BorderLayout(0, 5));
        JLabel legenda = new JLabel("Buscar por nome");
        legenda.setLabelFor(busca);
        busca.addActionListener(e -> buscar());
        lista.add(acoes(legenda, busca, botao("Buscar", this::buscar), botao("Mostrar todos", () -> {
            busca.setText("");
            buscar();
        })), BorderLayout.NORTH);
        lista.add(rolagem(tabela), BorderLayout.CENTER);
        tabela.aoSelecionar(this::preencher);
        pagina.add(formulario, BorderLayout.NORTH);
        pagina.add(lista, BorderLayout.CENTER);
        add(pagina);
        preencher();
    }

    private void novo() {
        tabela.clearSelection();
        preencher();
        nome.requestFocusInWindow();
    }

    private void preencher() {
        Aluno aluno = tabela.selecionado();
        boolean editando = aluno != null;
        modo.setText(editando ? "Editar aluno · " + aluno.getId() : "Novo aluno");
        cpf.setEditable(!editando);
        excluir.setEnabled(editando);
        nome.setText(editando ? aluno.getNome() : "");
        cpf.setText(editando ? aluno.getCpf() : "");
        telefone.setText(editando ? aluno.getTelefone() : "");
        nascimento.setText(editando ? DATA.format(aluno.getNascimento()) : "");
    }

    private void salvar() {
        Aluno aluno = tabela.selecionado();
        boolean aplicado = tela.alterar(aluno == null ? "Aluno cadastrado." : "Dados do aluno atualizados.", () -> {
            if (aluno == null) {
                academia.cadastrarAluno(nome.getText(), cpf.getText(), telefone.getText(), lerData(nascimento, "Nascimento"));
            } else {
                academia.alterarAluno(aluno.getId(), nome.getText(), telefone.getText(), lerData(nascimento, "Nascimento"));
            }
        });
        if (aplicado) {
            filtro = "";
            busca.setText("");
            atualizar();
            novo();
        }
    }

    private void excluir() {
        Aluno aluno = tabela.selecionado();
        if (aluno != null && tela.confirmar("Excluir o cadastro de " + aluno.getNome() + "?")
                && tela.alterar("Aluno excluído.", () -> academia.removerAluno(aluno.getId()))) {
            atualizar();
            novo();
        }
    }

    private void buscar() {
        filtro = busca.getText().strip();
        atualizar();
        tela.mensagem("Alunos encontrados: " + tabela.getRowCount() + ".", false);
    }

    void atualizar() {
        tela.consultar(() -> tabela.mostrar(filtro.isEmpty() ? academia.listarAlunosPorNome() : academia.buscarAluno(filtro)));
    }
}
