package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;

public class Produto implements Cobravel {
    private final int id;
    private final String nome;
    private final BigDecimal preco;
    private int estoque;

    public Produto(int id, String nome, BigDecimal preco, int estoque) throws RegraNegocioException {
        this.id = Validacao.id(id);
        this.nome = Validacao.nome(nome);
        this.preco = Validacao.preco(preco);
        if (estoque < 0) {
            throw new RegraNegocioException("O estoque inicial deve ser zero ou positivo.");
        }
        this.estoque = estoque;
    }

    public void verificarEstoque(int quantidade) throws RegraNegocioException {
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade precisa ser positiva.");
        }
        if (quantidade > estoque) {
            throw new RegraNegocioException("Estoque insuficiente de " + nome
                    + ". Solicitado: " + quantidade + ". Disponível: " + estoque + ".");
        }
    }

    public void retirar(int quantidade) throws RegraNegocioException {
        verificarEstoque(quantidade);
        estoque -= quantidade;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public int getEstoque() { return estoque; }
    public BigDecimal getPreco() { return preco; }

    @Override
    public BigDecimal calcularValor() {
        return preco;
    }

    @Override
    public String toString() {
        return id + " - " + nome;
    }
}
