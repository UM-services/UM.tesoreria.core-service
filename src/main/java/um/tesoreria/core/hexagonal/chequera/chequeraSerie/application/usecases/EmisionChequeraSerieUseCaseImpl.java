package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CreateChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.EmisionChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.UpdateChequeraSerieUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class EmisionChequeraSerieUseCaseImpl implements EmisionChequeraSerieUseCase {

    private final CreateChequeraSerieUseCase createUseCase;
    private final UpdateChequeraSerieUseCase updateUseCase;
    private final GetChequeraSerieByIdUseCase getByIdUseCase;

    @Override
    public ChequeraSerie crear(DatosSerie datos) {
        ChequeraSerie serie = ChequeraSerie.builder()
                .facultadId(datos.facultadId())
                .tipoChequeraId(datos.tipoChequeraId())
                .chequeraSerieId(datos.chequeraSerieId())
                .personaId(datos.personaId())
                .documentoId(datos.documentoId())
                .lectivoId(datos.lectivoId())
                .arancelTipoId(datos.arancelTipoId())
                .cursoId(datos.cursoId() == null ? 0 : datos.cursoId())
                .asentado(datos.asentado() == null ? (byte) 0 : datos.asentado())
                .geograficaId(datos.geograficaId())
                .fecha(datos.fecha() == null ? OffsetDateTime.now() : datos.fecha())
                .cuotasPagadas(datos.cuotasPagadas() == null ? 0 : datos.cuotasPagadas())
                .observaciones(datos.observaciones() == null ? "" : datos.observaciones())
                .alternativaId(datos.alternativaId())
                .algoPagado(datos.algoPagado() == null ? (byte) 0 : datos.algoPagado())
                .tipoImpresionId(datos.tipoImpresionId())
                .flagPayperTic(datos.flagPayperTic() == null ? (byte) 0 : datos.flagPayperTic())
                .usuarioId(datos.usuarioId())
                .enviado(datos.enviado() == null ? (byte) 0 : datos.enviado())
                .retenida(datos.retenida() == null ? (byte) 0 : datos.retenida())
                .version(datos.version() == null ? 0L : datos.version())
                .hpum(datos.hpum() == null ? (byte) 0 : datos.hpum())
                .becaPorcentaje(datos.becaPorcentaje() == null ? BigDecimal.ZERO : datos.becaPorcentaje())
                .becaResolucion(datos.becaResolucion())
                .becaFecha(datos.becaFecha())
                .becaUserId(datos.becaUserId())
                .build();
        return createUseCase.create(serie);
    }

    @Override
    public ChequeraSerie actualizar(Long chequeraId, DatosSerie datos) {
        ChequeraSerie actual = getByIdUseCase.getById(chequeraId)
                .orElseThrow(() -> new ChequeraSerieException(chequeraId));
        actual.setArancelTipoId(datos.arancelTipoId());
        actual.setCursoId(datos.cursoId());
        actual.setGeograficaId(datos.geograficaId());
        actual.setFecha(datos.fecha() == null ? OffsetDateTime.now() : datos.fecha());
        actual.setAlternativaId(datos.alternativaId());
        actual.setTipoImpresionId(datos.tipoImpresionId());
        actual.setUsuarioId(datos.usuarioId());
        actual.setEnviado(datos.enviado() == null ? (byte) 0 : datos.enviado());
        actual.setHpum(datos.hpum() == null ? (byte) 0 : datos.hpum());
        actual.setBecaPorcentaje(datos.becaPorcentaje() == null ? BigDecimal.ZERO : datos.becaPorcentaje());
        actual.setBecaResolucion(datos.becaResolucion());
        actual.setBecaFecha(datos.becaFecha());
        actual.setBecaUserId(datos.becaUserId());
        if (datos.cuotasPagadas() != null) {
            actual.setCuotasPagadas(datos.cuotasPagadas());
        }
        if (datos.algoPagado() != null) {
            actual.setAlgoPagado(datos.algoPagado());
        }
        if (datos.retenida() != null) {
            actual.setRetenida(datos.retenida());
        }
        return updateUseCase.update(actual, chequeraId);
    }
}
