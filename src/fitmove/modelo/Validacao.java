package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

final class Validacao {
    private Validacao() {
    }

    static int id(int valor) throws RegraNegocioException {
        if (valor <= 0) {
            throw new RegraNegocioException("O código deve ser positivo.");
        }
        return valor;
    }

    static String nome(String valor) throws RegraNegocioException {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException("Informe o nome.");
        }
        return valor.strip();
    }

    static BigDecimal preco(BigDecimal valor) throws RegraNegocioException {
        if (valor == null || valor.signum() <= 0) {
            throw new RegraNegocioException("O preço deve ser maior que zero.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new RegraNegocioException("Use no máximo duas casas decimais no preço.");
        }
        return valor.setScale(2, RoundingMode.UNNECESSARY);
    }
}
