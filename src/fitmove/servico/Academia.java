package fitmove.servico;

import fitmove.excecao.RegraNegocioException;
import fitmove.modelo.Aluno;
import fitmove.modelo.Matricula;
import fitmove.modelo.Mensalidade;
import fitmove.modelo.Plano;
import fitmove.modelo.TipoPlano;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Academia {
    private final List<Aluno> alunos = new ArrayList<>();
    private final List<Plano> planos = new ArrayList<>();
    private final List<Matricula> matriculas = new ArrayList<>();
    private int proximoIdAluno = 1;

    public Aluno cadastrarAluno(String nome, String cpf, String telefone, LocalDate nascimento)
            throws RegraNegocioException {
        return cadastrarAluno(proximoIdAluno, nome, cpf, telefone, nascimento);
    }

    public Aluno cadastrarAluno(int id, String nome, String cpf, String telefone, LocalDate nascimento)
            throws RegraNegocioException {
        Aluno novo = new Aluno(id, nome, cpf, telefone, nascimento);
        for (Aluno existente : alunos) {
            if (existente.getId() == id) throw new RegraNegocioException("Código de aluno já cadastrado.");
            if (existente.getCpf().equals(novo.getCpf())) throw new RegraNegocioException("Esse CPF já está cadastrado.");
        }
        alunos.add(novo);
        proximoIdAluno = Math.max(proximoIdAluno, id + 1);
        return novo;
    }

    public Aluno buscarAluno(int id) throws RegraNegocioException {
        for (Aluno aluno : alunos) {
            if (aluno.getId() == id) {
                return aluno;
            }
        }
        throw new RegraNegocioException("Aluno de código " + id + " não encontrado.");
    }

    public List<Aluno> buscarAluno(String nome) throws RegraNegocioException {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Digite parte do nome para buscar.");
        }
        String trecho = nome.strip().toLowerCase(Locale.ROOT);
        List<Aluno> encontrados = new ArrayList<>();
        for (Aluno aluno : listarAlunosPorNome()) {
            if (aluno.getNome().toLowerCase(Locale.ROOT).contains(trecho)) {
                encontrados.add(aluno);
            }
        }
        return encontrados;
    }

    public List<Aluno> listarAlunosPorNome() {
        List<Aluno> ordenados = new ArrayList<>(alunos);
        ordenados.sort(Comparator.comparing(Aluno::getNome, String.CASE_INSENSITIVE_ORDER));
        return ordenados;
    }

    public void alterarAluno(int id, String nome, String telefone, LocalDate nascimento)
            throws RegraNegocioException {
        buscarAluno(id).atualizarDados(nome, telefone, nascimento);
    }

    public void removerAluno(int id) throws RegraNegocioException {
        Aluno aluno = buscarAluno(id);
        for (Matricula matricula : matriculas) {
            if (matricula.getAluno().getId() == id) {
                throw new RegraNegocioException("O aluno possui histórico de matrícula.");
            }
        }
        alunos.remove(aluno);
    }

    public Plano cadastrarPlano(TipoPlano tipo, BigDecimal valorBase) throws RegraNegocioException {
        if (tipo == null) throw new RegraNegocioException("Escolha o tipo de plano.");
        int id = planos.stream().mapToInt(Plano::getId).max().orElse(0) + 1;
        Plano plano = tipo.criar(id, valorBase);
        cadastrarPlano(plano);
        return plano;
    }

    public void alterarValorPlano(int id, BigDecimal valorBase) throws RegraNegocioException {
        buscarPlano(id).alterarValorBase(valorBase);
    }

    public void removerPlano(int id) throws RegraNegocioException {
        Plano plano = buscarPlano(id);
        for (Matricula matricula : matriculas) {
            if (matricula.getPlano().getId() == id) {
                throw new RegraNegocioException("O plano possui histórico de matrícula.");
            }
        }
        planos.remove(plano);
    }

    public void cadastrarPlano(Plano plano) throws RegraNegocioException {
        if (plano == null) {
            throw new RegraNegocioException("Informe o plano.");
        }
        for (Plano existente : planos) {
            if (existente.getId() == plano.getId()) {
                throw new RegraNegocioException("Já existe um plano com esse código.");
            }
        }
        planos.add(plano);
    }

    public List<Aluno> listarAlunos() { return List.copyOf(alunos); }

    public List<Plano> listarPlanos() {
        return List.copyOf(planos);
    }

    public Plano buscarPlano(int id) throws RegraNegocioException {
        for (Plano plano : planos) {
            if (plano.getId() == id) {
                return plano;
            }
        }
        throw new RegraNegocioException("Plano de código " + id + " não encontrado.");
    }

    public Matricula matricular(int idAluno, int idPlano, LocalDate inicio)
            throws RegraNegocioException {
        Aluno aluno = buscarAluno(idAluno);
        Plano plano = buscarPlano(idPlano);
        Matricula matricula = new Matricula(matriculas.size() + 1, aluno, plano, inicio);
        matriculas.add(matricula);
        return matricula;
    }

    public Matricula restaurarMatricula(int id, int idAluno, int idPlano, LocalDate inicio,
                                        BigDecimal valorContratado) throws RegraNegocioException {
        if (id != matriculas.size() + 1) throw new RegraNegocioException("Sequência de matrículas inválida.");
        Matricula matricula = new Matricula(id, buscarAluno(idAluno), buscarPlano(idPlano), inicio, valorContratado);
        matriculas.add(matricula);
        return matricula;
    }

    public List<Matricula> listarTodasMatriculas() { return List.copyOf(matriculas); }

    public List<Matricula> listarMatriculasAtivas(LocalDate data) throws RegraNegocioException {
        if (data == null) {
            throw new RegraNegocioException("Informe a data do relatório.");
        }
        List<Matricula> ativas = new ArrayList<>();
        for (Matricula matricula : matriculas) {
            if (matricula.estaAtivaEm(data)) {
                ativas.add(matricula);
            }
        }
        return ativas;
    }

    private Matricula buscarMatricula(int id) throws RegraNegocioException {
        for (Matricula matricula : matriculas) {
            if (matricula.getId() == id) {
                return matricula;
            }
        }
        throw new RegraNegocioException("Matrícula de código " + id + " não encontrada.");
    }

    public void registrarPagamento(int idMatricula, int numeroParcela) throws RegraNegocioException {
        buscarMatricula(idMatricula).pagarParcela(numeroParcela);
    }

    public List<Mensalidade> mensalidadesEmAberto(int idMatricula) throws RegraNegocioException {
        List<Mensalidade> abertas = new ArrayList<>();
        for (Mensalidade mensalidade : buscarMatricula(idMatricula).getMensalidades()) {
            if (!mensalidade.isPaga()) {
                abertas.add(mensalidade);
            }
        }
        return abertas;
    }
}
