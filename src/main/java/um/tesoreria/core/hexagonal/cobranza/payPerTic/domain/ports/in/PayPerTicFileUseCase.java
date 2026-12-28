package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in;

import java.io.IOException;
import java.time.OffsetDateTime;

public interface PayPerTicFileUseCase {

    String generate(OffsetDateTime desde, OffsetDateTime hasta) throws IOException;

    void upload(String filename, String base64);

}
