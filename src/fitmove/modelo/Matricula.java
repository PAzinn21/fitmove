package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Matricula {
    private final int id;
    private final Aluno aluno;
    private final Plano plano;
    private final LocalDate inicio;
    private final BigDecimal valorContratado;
    private final List<Mensalidade> mensalidades = new ArrayList<>();

    public Matricula(int id, Aluno aluno, Plano plano, LocalDate inicio) throws RegraNegocioException {
        this(id, aluno, plano, inicio, plano == null ? null : plano.calcularValor());
    }

    public Matricula(int id, Aluno aluno, Plano plano, LocalDate inicio, BigDecimal valorContratado)
            throws RegraNegocioException {
        this.id = Validacao.id(id);
        if (aluno == null || plano == null || inicio == null) {
            throw new RegraNegocioException("A matrícula precisa de aluno, plano e data.");
        }
        this.aluno = aluno;
        this.plano = plano;
        this.inicio = inicio;
        this.valorContratado = Validacao.preco(valorContratado);
        gerarMensalidades();
    }

    private void gerarMensalidades() throws RegraNegocioException {
        int quantidade = plano.getNumeroParcelas();
        BigDecimal total = valorContratado;
        BigDecimal parcela = total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.DOWN);
        BigDecimal restante = total;
        for (int i = 0; i < quantidade; i++) {
            // A última parcela recebe eventuais centavos restantes.
            BigDecimal valor = i == quantidade - 1 ? restante : parcela;
            mensalidades.add(new Mensalidade(i + 1, inicio.plusMonths(i), valor));
            restante = restante.subtract(valor);
        }
    }

    public void pagarParcela(int numero) throws RegraNegocioException {
        if (numero < 1 || numero > mensalidades.size()) {
            throw new RegraNegocioException("Essa parcela não existe na matrícula.");
        }
        mensalidades.get(numero - 1).pagar();
    }

    public boolean estaAtivaEm(LocalDate data) {
        return !data.isBefore(inicio) && data.isBefore(inicio.plus(plano.getDuracao()));
    }

    public int getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Plano getPlano() { return plano; }
    public BigDecimal getValorContratado() { return valorContratado; }
    public LocalDate getInicio() { return inicio; }
    public List<Mensalidade> getMensalidades() { return List.copyOf(mensalidades); }

    @Override
    public String toString() {
        return "Matrícula " + id + " - " + aluno.getNome() + " (" + plano.getNome() + ")";
    }
}
