package fitmove.excecao;

public class ErroPersistenciaException extends Exception {
    private static final long serialVersionUID = 1L;
    public ErroPersistenciaException(String mensagem, Throwable causa) { super(mensagem, causa); }
    public ErroPersistenciaException(String mensagem) { super(mensagem); }
}
