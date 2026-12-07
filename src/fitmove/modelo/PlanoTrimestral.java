package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.Period;

public final class PlanoTrimestral extends Plano {
    public PlanoTrimestral(int id, BigDecimal mensalidade) throws RegraNegocioException {
        super(id, TipoPlano.TRIMESTRAL, mensalidade, Period.ofMonths(3));
    }

    @Override
    public int getNumeroParcelas() {
        return 3;
    }

    @Override
    public BigDecimal calcularValor() {
        return getValorBase().multiply(BigDecimal.valueOf(getNumeroParcelas()));
    }
}
