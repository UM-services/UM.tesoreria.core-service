package um.tesoreria.core.hexagonal.academico.curso.application.exception;


import java.text.MessageFormat;

public class CursoException extends RuntimeException {

    private static final long serialVersionUID = 6397067520729900565L;

    public CursoException(Integer claseChequeraId) {
        super(MessageFormat.format("Cannot find Curso (claseChequeraId) -> {0}", claseChequeraId));
    }

}
