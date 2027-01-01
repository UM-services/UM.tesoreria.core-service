package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.RecibosEmitidosReportPort;
import um.tesoreria.core.hexagonal.sheet.domain.ports.in.SheetUseCase;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Adaptador de la planilla de recibos emitidos sobre el generador de libro IVA existente.
 */
@Component
@RequiredArgsConstructor
public class RecibosEmitidosReportAdapter implements RecibosEmitidosReportPort {

    private final SheetUseCase sheetService;

    @Override
    public byte[] generar(LocalDate fechaDesde, LocalDate fechaHasta) {
        OffsetDateTime desde = fechaDesde.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime hasta = fechaHasta.atTime(23, 59, 59, 999_999_000).atOffset(ZoneOffset.UTC);
        return sheetService.generarLibroIvaXlsx(desde, hasta);
    }
}
