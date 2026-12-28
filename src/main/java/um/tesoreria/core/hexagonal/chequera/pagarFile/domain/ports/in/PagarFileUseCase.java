package um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.in;

import java.io.IOException;
import java.time.OffsetDateTime;

public interface PagarFileUseCase {

    String generateFiles(OffsetDateTime desde, OffsetDateTime hasta) throws IOException;

}
