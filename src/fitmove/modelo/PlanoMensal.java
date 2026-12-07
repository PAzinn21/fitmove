package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.Period;

public final class PlanoMensal extends Plano {
    public PlanoMensal(int id, BigDecimal mensalidade) throws RegraNegocioException {
        super(id, TipoPlano.MENSAL, mensalidade, Period.ofMonths(1));
    }

    @Override
    public BigDecimal calcularValor() {
        return getValorBase();
    }
}
