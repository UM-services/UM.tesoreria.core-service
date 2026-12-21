package um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.LegacyChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.in.SincronizeUseCase;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.ports.in.SpoterUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LegacyChequeraGatewayAdapter implements LegacyChequeraGateway {

    private final SpoterUseCase spoterUseCase;
    private final SincronizeUseCase sincronizeUseCase;

    @Override
    public void sincronizarCarreraAlumno(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        sincronizeUseCase.sincronizeCarreraAlumno(facultadId, personaId, documentoId);
    }

    @Override
    public Optional<ChequeraSerieData> makeChequeraSpoter(SpoterDataData data, Integer lectivoId, Integer cursoId) {
        return spoterUseCase.makeChequeraSpoter(data.getPersonaId(), data.getDocumentoId(),
                        data.getApellido() == null ? "" : data.getApellido(),
                        data.getNombre() == null ? "" : data.getNombre(), data.getFacultadId(),
                        data.getGeograficaId(), lectivoId, data.getPlanId(), data.getCarreraId(),
                        data.getEmailPersonal() == null ? "" : data.getEmailPersonal(),
                        data.getCelular() == null ? "" : data.getCelular(), cursoId)
                .map(s -> ChequeraSerieData.builder()
                        .chequeraId(s.chequeraId()).facultadId(s.facultadId())
                        .tipoChequeraId(s.tipoChequeraId()).chequeraSerieId(s.chequeraSerieId())
                        .personaId(s.personaId()).documentoId(s.documentoId())
                        .lectivoId(s.lectivoId()).arancelTipoId(s.arancelTipoId()).cursoId(s.cursoId())
                        .asentado(s.asentado()).geograficaId(s.geograficaId()).fecha(s.fecha())
                        .cuotasPagadas(s.cuotasPagadas()).observaciones(s.observaciones())
                        .alternativaId(s.alternativaId()).algoPagado(s.algoPagado())
                        .tipoImpresionId(s.tipoImpresionId()).flagPayperTic(s.flagPayperTic())
                        .usuarioId(s.usuarioId()).enviado(s.enviado()).retenida(s.retenida())
                        .version(s.version()).hpum(s.hpum()).becaPorcentaje(s.becaPorcentaje())
                        .becaResolucion(s.becaResolucion()).becaFecha(s.becaFecha())
                        .becaUserId(s.becaUserId()).build());
    }
}
