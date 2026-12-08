package fitmove.persistencia;

import fitmove.aplicacao.RepositorioFitMove;
import fitmove.excecao.ErroPersistenciaException;
import fitmove.excecao.RegraNegocioException;
import fitmove.modelo.*;
import fitmove.servico.Academia;
import fitmove.servico.Caixa;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Responsável exclusivamente pela gravação e recuperação dos dados do FitMove. */
public class PersistenciaFitMove implements RepositorioFitMove {
    private final Path arquivo;

    public PersistenciaFitMove(Path arquivo) {
        if (arquivo == null) throw new IllegalArgumentException("O caminho do arquivo é obrigatório.");
        this.arquivo = arquivo.toAbsolutePath().normalize();
    }

    /** Mantido aberto durante a sessão para impedir duas gravações concorrentes na mesma base. */
    public FileChannel reservar() throws ErroPersistenciaException {
        Path trava = arquivo.resolveSibling(arquivo.getFileName() + ".lock");
        try {
            Files.createDirectories(arquivo.getParent());
            FileChannel canal = FileChannel.open(trava, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            try {
                if (canal.tryLock() == null) throw new OverlappingFileLockException();
                return canal;
            } catch (OverlappingFileLockException ex) {
                canal.close();
                throw new ErroPersistenciaException("Esta base já está aberta em outra janela do FitMove.");
            } catch (IOException ex) {
                canal.close();
                throw ex;
            }
        } catch (IOException ex) {
            throw new ErroPersistenciaException("Não foi possível abrir a pasta de dados: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void salvar(Academia academia, Caixa caixa) throws ErroPersistenciaException {
        try {
            Files.createDirectories(arquivo.getParent());
            Path temporario = Files.createTempFile(arquivo.getParent(), "fitmove-", ".tmp");
            try {
                escrever(temporario, academia, caixa);
                try {
                    Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporario);
            }
        } catch (IOException ex) {
            throw new ErroPersistenciaException("Não foi possível salvar o arquivo: " + ex.getMessage(), ex);
        }
    }

    private void escrever(Path destino, Academia academia, Caixa caixa) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            out.write("# FITMOVE;2");
            out.newLine();
            for (Aluno a : academia.listarAlunos()) {
                linha(out, "A", n(a.getId()), e(a.getNome()), e(a.getCpf()), e(a.getTelefone()), n(a.getNascimento()));
            }
            for (Plano p : academia.listarPlanos()) {
                String tipo = p.getTipo().name();
                linha(out, "P", n(p.getId()), tipo, p.getValorBase().toPlainString());
            }
            for (Matricula m : academia.listarTodasMatriculas()) {
                StringBuilder pagos = new StringBuilder();
                for (Mensalidade mensalidade : m.getMensalidades()) {
                    if (mensalidade.isPaga()) {
                        if (pagos.length() > 0) pagos.append(",");
                        pagos.append(mensalidade.getNumero());
                    }
                }
                linha(out, "M", n(m.getId()), n(m.getAluno().getId()), n(m.getPlano().getId()),
                        n(m.getInicio()), pagos.toString(), m.getValorContratado().toPlainString());
            }
            for (Produto p : caixa.listarProdutos()) {
                linha(out, "R", n(p.getId()), e(p.getNome()), p.getPreco().toPlainString(), n(p.getEstoque()));
            }
            for (Venda v : caixa.listarVendas()) {
                StringBuilder ids = new StringBuilder();
                for (Produto p : v.getProdutos()) {
                    if (ids.length() > 0) ids.append(",");
                    ids.append(p.getId());
                }
                linha(out, "V", n(v.getId()), n(v.getData()), ids.toString(), v.getValorTotal().toPlainString());
            }
        }
    }

    @Override
    public boolean carregar(Academia academia, Caixa caixa) throws ErroPersistenciaException {
        boolean versaoE3;
        List<String[]> registros = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String cabecalho = in.readLine();
            versaoE3 = "# FITMOVE;1".equals(cabecalho);
            if (!versaoE3 && !"# FITMOVE;2".equals(cabecalho)) {
                throw new IOException("Cabeçalho ou versão do arquivo inválido.");
            }
            String linha;
            int numero = 1;
            while ((linha = in.readLine()) != null) {
                numero++;
                if (linha.isBlank()) continue;
                String[] c = linha.split(";", -1);
                if (c.length < 2) throw new IOException("Registro inválido na linha " + numero + ".");
                if (!List.of("A", "P", "M", "R", "V").contains(c[0]))
                    throw new IOException("Tipo de registro desconhecido na linha " + numero + ".");
                registros.add(c);
            }
        } catch (NoSuchFileException ex) {
            return false;
        } catch (IOException ex) {
            throw new ErroPersistenciaException("Não foi possível carregar os dados: " + ex.getMessage(), ex);
        }

        try {
            // Primeiro são reconstruídos os objetos independentes.
            for (String[] c : registros) if ("A".equals(c[0])) {
                exigir(c, 6); academia.cadastrarAluno(i(c[1]), u(c[2]), u(c[3]), u(c[4]), d(c[5]));
            }
            for (String[] c : registros) if ("P".equals(c[0])) {
                exigir(c, 4); int id = i(c[1]); BigDecimal valor = new BigDecimal(c[3]);
                Plano plano = TipoPlano.valueOf(c[2]).criar(id, valor);
                academia.cadastrarPlano(plano);
            }
            for (String[] c : registros) if ("R".equals(c[0])) {
                exigir(c, 5); caixa.cadastrarProduto(new Produto(i(c[1]), u(c[2]), new BigDecimal(c[3]), i(c[4])));
            }
            for (String[] c : registros) if ("M".equals(c[0])) {
                exigir(c, versaoE3 ? 6 : 7);
                BigDecimal total = versaoE3 ? academia.buscarPlano(i(c[3])).calcularValor() : new BigDecimal(c[6]);
                Matricula m = academia.restaurarMatricula(i(c[1]), i(c[2]), i(c[3]), d(c[4]), total);
                if (!c[5].isBlank()) for (String parcela : c[5].split(",")) academia.registrarPagamento(m.getId(), i(parcela));
            }
            for (String[] c : registros) if ("V".equals(c[0])) {
                exigir(c, 5); List<Produto> itens = new ArrayList<>();
                for (String id : c[3].split(",")) itens.add(buscarProduto(caixa, i(id)));
                Venda venda = new Venda(i(c[1]), d(c[2]), itens, new BigDecimal(c[4]));
                caixa.restaurarVenda(venda);
            }
        } catch (RuntimeException | RegraNegocioException ex) {
            throw new ErroPersistenciaException("Arquivo contém dados inválidos ou incompatíveis: " + ex.getMessage(), ex);
        }
        return true;
    }

    private static Produto buscarProduto(Caixa caixa, int id) {
        return caixa.listarProdutos().stream().filter(p -> p.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Produto da venda não encontrado: " + id));
    }
    private static void linha(BufferedWriter out, String... campos) throws IOException {
        out.write(String.join(";", campos)); out.newLine();
    }
    private static void exigir(String[] c, int tamanho) {
        if (c.length != tamanho) throw new IllegalArgumentException("Quantidade de campos incorreta no registro " + c[0]);
    }
    private static String e(String valor) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(valor.getBytes(StandardCharsets.UTF_8));
    }
    private static String u(String valor) {
        return new String(Base64.getUrlDecoder().decode(valor), StandardCharsets.UTF_8);
    }
    private static String n(Object valor) { return valor.toString(); }
    private static int i(String valor) { return Integer.parseInt(valor); }
    private static LocalDate d(String valor) { return LocalDate.parse(valor); }
}
