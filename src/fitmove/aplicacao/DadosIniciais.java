package fitmove.aplicacao;

import fitmove.excecao.RegraNegocioException;
import fitmove.modelo.*;
import fitmove.servico.Academia;
import fitmove.servico.Caixa;
import java.math.BigDecimal;
import java.time.LocalDate;

final class DadosIniciais {
    private DadosIniciais() {}
    static void preencher(Academia academia, Caixa caixa)
            throws RegraNegocioException {
        academia.cadastrarPlano(new PlanoMensal(1, new BigDecimal("100.00")));
        academia.cadastrarPlano(new PlanoTrimestral(2, new BigDecimal("90.00")));
        academia.cadastrarPlano(new PlanoDiaria(3, new BigDecimal("25.00")));
        academia.cadastrarAluno("Ana Lima", "00000000002", "62900000002", LocalDate.of(2003, 5, 9));
        academia.cadastrarAluno("Bruno Dias", "00000000001", "62900000001", LocalDate.of(2002, 4, 8));
        academia.cadastrarAluno("Carla Souza", "00000000004", "62900000004", LocalDate.of(2001, 8, 12));
        academia.cadastrarAluno("Daniel Alves", "00000000005", "62900000005", LocalDate.of(1999, 2, 21));
        academia.cadastrarAluno("Eduarda Melo", "00000000006", "62900000006", LocalDate.of(2004, 11, 3));
        academia.cadastrarAluno("Felipe Costa", "00000000007", "62900000007", LocalDate.of(1998, 7, 18));
        academia.cadastrarAluno("Gabriela Rocha", "00000000008", "62900000008", LocalDate.of(2000, 1, 30));
        academia.cadastrarAluno("Henrique Lima", "00000000009", "62900000009", LocalDate.of(2002, 9, 14));
        academia.cadastrarAluno("Isabela Martins", "00000000010", "62900000010", LocalDate.of(2003, 3, 25));
        academia.cadastrarAluno("João Pedro", "00000000011", "62900000011", LocalDate.of(1997, 6, 6));
        academia.cadastrarAluno("Larissa Nunes", "00000000012", "62900000012", LocalDate.of(2001, 12, 1));
        academia.matricular(1, 2, LocalDate.of(2026, 11, 26));
        caixa.cadastrarProduto(new Produto(1, "Água", new BigDecimal("5.00"), 20));
        caixa.cadastrarProduto(new Produto(2, "Barra de cereal", new BigDecimal("7.00"), 15));
        caixa.cadastrarProduto(new Produto(3, "Isotônico", new BigDecimal("8.50"), 10));
    }
}
