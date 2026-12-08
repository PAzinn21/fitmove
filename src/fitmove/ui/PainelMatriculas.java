package fitmove.ui;

import fitmove.modelo.*;
import fitmove.servico.Academia;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import static fitmove.ui.Componentes.*;

final class PainelMatriculas extends JPanel {
    private final Academia academia;
    private final PainelFitMove tela;
    private final JComboBox<Aluno> aluno = new JComboBox<>();
    private final JComboBox<Plano> plano = new JComboBox<>();
    private final JTextField inicio = new JTextField(DATA.format(LocalDate.now()), 10);
    private final JTextField referencia = new JTextField(DATA.format(LocalDate.now()), 10);
    private final JCheckBox ativas = new JCheckBox("Somente ativas em");
    private final JCheckBox abertas = new JCheckBox("Somente em aberto");
    private final JLabel detalhe = titulo("Parcelas da matrícula");
    private final JButton pagar = principal("Registrar pagamento", this::pagar);
    private final Tabela<Matricula> matriculas = new Tabela<>(
            new String[]{"Nº", "Aluno", "Plano", "Início", "Valor contratado"},
            m -> new Object[]{m.getId(), m.getAluno().getNome(), m.getPlano().getNome(),
                    DATA.format(m.getInicio()), moeda(m.getValorContratado())});
    private final Tabela<Mensalidade> parcelas = new Tabela<>(
            new String[]{"Nº", "Vencimento", "Valor", "Situação"},
            m -> new Object[]{m.getNumero(), DATA.format(m.getVencimento()), moeda(m.getValor()), m.isPaga() ? "Paga" : "Em aberto"});

    PainelMatriculas(Academia academia, PainelFitMove tela) {
        super(new BorderLayout());
        this.academia = academia;
        this.tela = tela;
        JPanel pagina = pagina();
        JPanel form = bloco("Nova matrícula",
                campos(campo("Aluno", aluno), campo("Plano", plano), campo("Início (dd/mm/aaaa)", inicio)),
                acoes(principal("Matricular", this::matricular)));
        JPanel superior = new JPanel(new BorderLayout(0, 4));
        JLabel lista = new JLabel("Matrículas");
        referencia.getAccessibleContext().setAccessibleName("Data do relatório");
        referencia.setEnabled(false);
        ativas.addActionListener(e -> {
            referencia.setEnabled(ativas.isSelected());
            filtrar();
        });
        referencia.addActionListener(e -> filtrar());
        superior.add(acoes(lista, ativas, referencia, botao("Aplicar filtro", this::filtrar)), BorderLayout.NORTH);
        superior.add(rolagem(matriculas), BorderLayout.CENTER);

        JPanel inferior = new JPanel(new BorderLayout(0, 4));
        inferior.add(acoes(detalhe, abertas, pagar), BorderLayout.NORTH);
        inferior.add(rolagem(parcelas), BorderLayout.CENTER);
        abertas.addActionListener(e -> atualizarParcelas());
        matriculas.aoSelecionar(this::atualizarParcelas);
        parcelas.aoSelecionar(() -> pagar.setEnabled(parcelas.selecionado() != null));
        pagar.setEnabled(false);

        JSplitPane listas = new JSplitPane(JSplitPane.VERTICAL_SPLIT, superior, inferior);
        listas.setBorder(null);
        listas.setResizeWeight(0.53);
        superior.setPreferredSize(new Dimension(640, 190));
        inferior.setPreferredSize(new Dimension(640, 165));
        pagina.add(form, BorderLayout.NORTH);
        pagina.add(listas, BorderLayout.CENTER);
        add(pagina);
    }

    void atualizar() {
        opcoes(aluno, academia.listarAlunosPorNome());
        opcoes(plano, academia.listarPlanos());
        filtrar();
    }

    private void filtrar() {
        tela.consultar(() -> {
            List<Matricula> lista = ativas.isSelected()
                    ? academia.listarMatriculasAtivas(lerData(referencia, "Data do relatório"))
                    : academia.listarTodasMatriculas();
            matriculas.mostrar(lista);
            if (matriculas.selecionado() == null && !lista.isEmpty()) matriculas.selecionar(lista.get(0));
            atualizarParcelas();
        });
    }

    private void atualizarParcelas() {
        Matricula m = matriculas.selecionado();
        detalhe.setText(m == null ? "Parcelas da matrícula" : "Parcelas · matrícula " + m.getId());
        tela.consultar(() -> parcelas.mostrar(m == null ? List.of()
                : abertas.isSelected() ? academia.mensalidadesEmAberto(m.getId()) : m.getMensalidades()));
        pagar.setEnabled(parcelas.selecionado() != null);
    }

    private void matricular() {
        // O serviço cria a matrícula e as parcelas. A tela seleciona a linha criada.
        if (tela.alterar("Matrícula registrada. As parcelas estão na tabela abaixo.", () ->
                academia.matricular(escolha(aluno, "Cadastre um aluno para matricular.").getId(),
                        escolha(plano, "Cadastre um plano para matricular.").getId(), lerData(inicio, "Início")))) {
            ativas.setSelected(false);
            referencia.setEnabled(false);
            filtrar();
            int ultima = matriculas.getRowCount() - 1;
            matriculas.setRowSelectionInterval(ultima, ultima);
            matriculas.scrollRectToVisible(matriculas.getCellRect(ultima, 0, true));
        }
    }

    private void pagar() {
        Matricula m = matriculas.selecionado();
        Mensalidade parcela = parcelas.selecionado();
        if (m != null && parcela != null && tela.alterar("Pagamento registrado.", () ->
                academia.registrarPagamento(m.getId(), parcela.getNumero()))) atualizarParcelas();
    }
}
