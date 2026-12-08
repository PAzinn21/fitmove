package fitmove;

import fitmove.aplicacao.SessaoFitMove;
import fitmove.excecao.ErroPersistenciaException;
import fitmove.excecao.RegraNegocioException;
import fitmove.persistencia.PersistenciaFitMove;
import fitmove.ui.PainelFitMove;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Principal {
    private static final Path ARQUIVO = Path.of("dados", "fitmove.csv");

    public static void main(String[] args) {
        boolean console = args.length == 1 && "--console".equals(args[0]);
        if (!console && GraphicsEnvironment.isHeadless()) {
            System.err.println("Para abrir a janela, use o FitMove em um computador com interface gráfica.");
            return;
        }
        PersistenciaFitMove arquivo = new PersistenciaFitMove(ARQUIVO);
        try (FileChannel reserva = arquivo.reservar()) {
            SessaoFitMove sessao = new SessaoFitMove(arquivo);
            if (console) {
                System.out.println("FitMove | Consulta pelo console");
                System.out.println("Alunos: " + sessao.getAcademia().listarAlunos().size());
                System.out.println("Planos: " + sessao.getAcademia().listarPlanos().size());
                System.out.println("Matrículas: " + sessao.getAcademia().listarTodasMatriculas().size());
                System.out.println("Produtos: " + sessao.getCaixa().listarProdutos().size());
                System.out.println("Vendas: " + sessao.getCaixa().listarVendas().size());
                System.out.println("Alunos por nome: " + sessao.getAcademia().listarAlunosPorNome());
                return;
            }
            // A reserva do arquivo é liberada assim que a janela fecha.
            CountDownLatch fechada = new CountDownLatch(1);
            SwingUtilities.invokeAndWait(() -> PainelFitMove.abrirJanela(sessao, fechada::countDown));
            fechada.await();
        } catch (ErroPersistenciaException | RegraNegocioException | IOException ex) {
            informar(console, ex.getMessage());
        } catch (InvocationTargetException ex) {
            informar(console, "Não foi possível abrir a janela: " + ex.getCause());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void informar(boolean console, String mensagem) {
        if (console) System.err.println(mensagem);
        else SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, mensagem,
                "FitMove", JOptionPane.ERROR_MESSAGE));
    }
}
