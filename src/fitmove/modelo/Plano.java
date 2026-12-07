package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.Period;

public abstract class Plano implements Cobravel {
    private final int id;
    private final TipoPlano tipo;
    private final Period duracao;
    private BigDecimal valorBase;

    protected Plano(int id, TipoPlano tipo, BigDecimal valorBase, Period duracao)
            throws RegraNegocioException {
        this.id = Validacao.id(id);
        this.tipo = java.util.Objects.requireNonNull(tipo);
        if (duracao == null || duracao.isZero() || duracao.isNegative()) {
            throw new RegraNegocioException("A duração do plano deve ser positiva.");
        }
        this.duracao = duracao;
        this.valorBase = Validacao.preco(valorBase);
    }

    public int getId() { return id; }
    public String getNome() { return tipo.toString(); }
    public TipoPlano getTipo() { return tipo; }
    public Period getDuracao() { return duracao; }
    public BigDecimal getValorBase() { return valorBase; }

    public void alterarValorBase(BigDecimal novoValor) throws RegraNegocioException {
        valorBase = Validacao.preco(novoValor);
    }

    public int getNumeroParcelas() {
        return 1;
    }

    @Override
    public abstract BigDecimal calcularValor();

    @Override
    public String toString() {
        return id + " - " + getNome();
    }
}
