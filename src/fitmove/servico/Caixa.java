package fitmove.servico;

import fitmove.excecao.RegraNegocioException;
import fitmove.modelo.Cobravel;
import fitmove.modelo.Produto;
import fitmove.modelo.Venda;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Caixa {
    private final Map<Integer, Produto> produtos = new LinkedHashMap<>();
    private final List<Venda> vendas = new ArrayList<>();

    public Produto cadastrarProduto(String nome, BigDecimal preco, int estoque) throws RegraNegocioException {
        int id = produtos.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        Produto produto = new Produto(id, nome, preco, estoque);
        cadastrarProduto(produto);
        return produto;
    }

    public void cadastrarProduto(Produto produto) throws RegraNegocioException {
        if (produto == null) {
            throw new RegraNegocioException("Informe o produto.");
        }
        if (produtos.containsKey(produto.getId())) {
            throw new RegraNegocioException("Já existe um produto com esse código.");
        }
        produtos.put(produto.getId(), produto);
    }

    public List<Produto> listarProdutos() { return List.copyOf(produtos.values()); }

    public void restaurarVenda(Venda venda) throws RegraNegocioException {
        if (venda == null || venda.getId() != vendas.size() + 1) {
            throw new RegraNegocioException("Sequência de vendas inválida.");
        }
        vendas.add(venda);
    }

    // O mesmo laço atende planos, produtos e listas que misturam os dois.
    public BigDecimal calcularTotal(List<? extends Cobravel> itens) throws RegraNegocioException {
        if (itens == null) {
            throw new RegraNegocioException("Informe os itens para calcular o total.");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Cobravel item : itens) {
            if (item == null) {
                throw new RegraNegocioException("Há um item inválido na cobrança.");
            }
            total = total.add(item.calcularValor());
        }
        return total;
    }

    // Cada código representa uma unidade, como a leitura no caixa da lanchonete.
    public Venda registrarVenda(LocalDate data, List<Integer> codigos) throws RegraNegocioException {
        if (data == null || codigos == null || codigos.isEmpty()) {
            throw new RegraNegocioException("Informe a data e ao menos um produto.");
        }
        List<Produto> itens = new ArrayList<>();
        Map<Produto, Integer> quantidades = new LinkedHashMap<>();
        for (Integer codigo : codigos) {
            Produto produto = produtos.get(codigo);
            if (produto == null) {
                throw new RegraNegocioException("Produto não cadastrado: " + codigo + ".");
            }
            int quantidade = quantidades.getOrDefault(produto, 0) + 1;
            produto.verificarEstoque(quantidade);
            quantidades.put(produto, quantidade);
            itens.add(produto);
        }

        // A venda e o estoque só mudam depois que a compra inteira é validada.
        Venda venda = new Venda(vendas.size() + 1, data, itens, calcularTotal(itens));
        for (Map.Entry<Produto, Integer> item : quantidades.entrySet()) {
            item.getKey().retirar(item.getValue());
        }
        vendas.add(venda);
        return venda;
    }

    public List<Venda> listarVendas() {
        return List.copyOf(vendas);
    }
}
