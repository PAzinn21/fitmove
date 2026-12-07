package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.Period;

public final class PlanoDiaria extends Plano {
    public PlanoDiaria(int id, BigDecimal valorDiaria) throws RegraNegocioException {
        super(id, TipoPlano.DIARIA, valorDiaria, Period.ofDays(1));
    }

    @Override
    public BigDecimal calcularValor() {
        return getValorBase();
    }
}
