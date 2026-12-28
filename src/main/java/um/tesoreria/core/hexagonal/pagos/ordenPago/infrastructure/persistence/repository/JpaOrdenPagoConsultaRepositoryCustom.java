package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import java.time.OffsetDateTime;
import java.util.List;

public interface JpaOrdenPagoConsultaRepositoryCustom {

    List<Long> searchIds(Integer ejercicioId,
                         Integer geograficaId,
                         Integer proveedorId,
                         OffsetDateTime desde,
                         OffsetDateTime hastaExclusivo,
                         Long numeroValor,
                         String texto);
}
