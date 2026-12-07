package fitmove.modelo;

import fitmove.excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Venda {
    private final int id;
    private final LocalDate data;
    private final List<Produto> produtos;
    private final BigDecimal valorTotal;

    public Venda(int id, LocalDate data, List<Produto> produtos, BigDecimal valorTotal)
            throws RegraNegocioException {
        this.id = Validacao.id(id);
        if (data == null || produtos == null || produtos.isEmpty()) {
            throw new RegraNegocioException("A venda precisa de data e produtos.");
        }
        for (Produto produto : produtos) {
            if (produto == null) {
                throw new RegraNegocioException("Há um produto inválido na venda.");
            }
        }
        this.data = data;
        this.produtos = List.copyOf(produtos);
        this.valorTotal = Validacao.preco(valorTotal);
    }

    public int getId() { return id; }
    public LocalDate getData() { return data; }
    public List<Produto> getProdutos() { return produtos; }
    public BigDecimal getValorTotal() { return valorTotal; }

    @Override
    public String toString() {
        return "Venda " + id + " (" + produtos.size() + " un.)";
    }
}
