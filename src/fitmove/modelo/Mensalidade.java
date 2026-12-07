package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Mensalidade {
    private final int numero;
    private final LocalDate vencimento;
    private final BigDecimal valor;
    private boolean paga;

    // O número identifica a parcela dentro da matrícula.
    Mensalidade(int numero, LocalDate vencimento, BigDecimal valor) throws RegraNegocioException {
        this.numero = Validacao.id(numero);
        if (vencimento == null) {
            throw new RegraNegocioException("Informe a data de vencimento.");
        }
        this.vencimento = vencimento;
        this.valor = Validacao.preco(valor);
    }

    void pagar() throws RegraNegocioException {
        if (paga) {
            throw new RegraNegocioException("A parcela " + numero + " já foi paga.");
        }
        paga = true;
    }

    public int getNumero() { return numero; }
    public LocalDate getVencimento() { return vencimento; }
    public BigDecimal getValor() { return valor; }
    public boolean isPaga() { return paga; }

    @Override
    public String toString() {
        return "Parcela " + numero + " (" + (paga ? "paga" : "em aberto") + ")";
    }
}
