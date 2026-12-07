package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;

public enum TipoPlano {
    MENSAL("Mensal"), TRIMESTRAL("Trimestral"), DIARIA("Diária");

    private final String nome;

    TipoPlano(String nome) { this.nome = nome; }

    public Plano criar(int id, BigDecimal valorBase) throws RegraNegocioException {
        return switch (this) {
            case MENSAL -> new PlanoMensal(id, valorBase);
            case TRIMESTRAL -> new PlanoTrimestral(id, valorBase);
            case DIARIA -> new PlanoDiaria(id, valorBase);
        };
    }

    @Override public String toString() { return nome; }
}
