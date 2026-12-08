package fitmove.aplicacao;

import fitmove.excecao.ErroPersistenciaException;
import fitmove.servico.Academia;
import fitmove.servico.Caixa;

public interface RepositorioFitMove {
    /** Retorna false apenas quando ainda não existe uma base. */
    boolean carregar(Academia academia, Caixa caixa) throws ErroPersistenciaException;
    void salvar(Academia academia, Caixa caixa) throws ErroPersistenciaException;
}
