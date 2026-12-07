package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.time.LocalDate;

public class Aluno {
    private final int id;
    private final String cpf;
    private String nome;
    private String telefone;
    private LocalDate nascimento;

    public Aluno(int id, String nome, String cpf, String telefone, LocalDate nascimento)
            throws RegraNegocioException {
        this.id = Validacao.id(id);
        if (cpf == null || !cpf.strip().matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) {
            throw new RegraNegocioException("Informe um CPF com 11 dígitos.");
        }
        this.cpf = cpf.strip().replace(".", "").replace("-", "");
        atualizarDados(nome, telefone, nascimento);
    }

    public final void atualizarDados(String nome, String telefone, LocalDate nascimento)
            throws RegraNegocioException {
        String nomeValidado = Validacao.nome(nome);
        String numero = telefone == null ? "" : telefone.replaceAll("[() \\-]", "");
        if (!numero.matches("[0-9]{10,11}")) {
            throw new RegraNegocioException("Informe o telefone com DDD.");
        }
        if (nascimento == null || nascimento.isAfter(LocalDate.now())) {
            throw new RegraNegocioException("Informe uma data de nascimento válida.");
        }
        this.nome = nomeValidado;
        this.telefone = numero;
        this.nascimento = nascimento;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getTelefone() { return telefone; }
    public LocalDate getNascimento() { return nascimento; }

    @Override
    public String toString() {
        return id + " - " + nome;
    }
}
