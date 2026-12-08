package fitmove.aplicacao;

import fitmove.excecao.ErroPersistenciaException;
import fitmove.excecao.RegraNegocioException;
import fitmove.servico.Academia;
import fitmove.servico.Caixa;

public final class SessaoFitMove {
    @FunctionalInterface
    public interface Alteracao {
        void executar() throws RegraNegocioException;
    }

    private final Academia academia = new Academia();
    private final Caixa caixa = new Caixa();
    private final RepositorioFitMove repositorio;
    private boolean pendente;

    public SessaoFitMove(RepositorioFitMove repositorio)
            throws ErroPersistenciaException, RegraNegocioException {
        this.repositorio = repositorio;
        if (!repositorio.carregar(academia, caixa)) {
            DadosIniciais.preencher(academia, caixa);
            salvar();
        }
    }

    public void alterar(Alteracao operacao) throws RegraNegocioException, ErroPersistenciaException {
        operacao.executar();
        pendente = true;
        salvar();
    }

    public void salvar() throws ErroPersistenciaException {
        repositorio.salvar(academia, caixa);
        pendente = false;
    }

    public Academia getAcademia() { return academia; }
    public Caixa getCaixa() { return caixa; }
    public boolean temPendencia() { return pendente; }
}
