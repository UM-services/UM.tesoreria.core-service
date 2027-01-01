package um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in;

import java.util.List;

public interface PublicarCorreoUseCase {

    String publicar(String remitente, List<String> para, String replyTo, String asunto, String cuerpo,
                    String referenciaTipo, String referenciaId);

}
