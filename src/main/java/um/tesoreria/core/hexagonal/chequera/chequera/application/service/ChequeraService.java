package um.tesoreria.core.hexagonal.chequera.chequera.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaDetalleData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraEliminadaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieDetalleData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraStatusData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DebitoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.MercadoPagoContextData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.ChequeraGateway;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChequeraService implements ChequeraFacadeUseCase {

    private final ChequeraGateway gateway;

    @Transactional
    @Override
    public void deleteByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId) {
        ChequeraSerieData serie = gateway.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        deleteRowsByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        gateway.markControlEliminada(facultadId, tipoChequeraId, chequeraSerieId);
        if (!gateway.existsEliminada(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            gateway.registerEliminada(ChequeraEliminadaData.builder()
                    .facultadId(serie.getFacultadId())
                    .tipoChequeraId(serie.getTipoChequeraId())
                    // Paridad con el legacy: el tercer argumento era chequeraId (clave de serie).
                    .chequeraSerieId(serie.getChequeraId())
                    .personaId(serie.getPersonaId())
                    .documentoId(serie.getDocumentoId())
                    .lectivoId(serie.getLectivoId())
                    .arancelTipoId(serie.getArancelTipoId())
                    .cursoId(serie.getCursoId())
                    .asentado(serie.getAsentado())
                    .geograficaId(serie.getGeograficaId())
                    .fecha(serie.getFecha())
                    .cuotasPagadas(serie.getCuotasPagadas())
                    .observaciones(serie.getObservaciones())
                    .alternativaId(serie.getAlternativaId())
                    .algoPagado(serie.getAlgoPagado())
                    .tipoImpresionId(serie.getTipoImpresionId())
                    .usuarioId(usuarioId)
                    .build());
        }
    }

    @Transactional
    @Override
    public void deleteRowsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        gateway.deleteAsientosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        gateway.deletePagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        gateway.deleteCuotas(facultadId, tipoChequeraId, chequeraSerieId);
        gateway.deleteAlternativas(facultadId, tipoChequeraId, chequeraSerieId);
        gateway.deleteTotales(facultadId, tipoChequeraId, chequeraSerieId);
        gateway.deleteSerie(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Transactional
    @Override
    public void extendDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        ChequeraSerieData serie = gateway.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        var optionalDebito = gateway.findLastDebito(facultadId, tipoChequeraId, chequeraSerieId,
                serie.getAlternativaId());
        if (optionalDebito.isEmpty()) {
            return;
        }
        DebitoData lastDebito = optionalDebito.get();
        if (lastDebito.getFechaBaja() != null) {
            return;
        }
        Map<String, DebitoData> debitos = gateway.findDebitosByAlternativa(facultadId, tipoChequeraId,
                        chequeraSerieId, serie.getAlternativaId(), lastDebito.getDebitoTipoId()).stream()
                .collect(Collectors.toMap(DebitoData::cuotaKey, debito -> debito));
        for (ChequeraCuotaData cuota : gateway.findCuotas(facultadId, tipoChequeraId, chequeraSerieId,
                serie.getAlternativaId())) {
            if (!debitos.containsKey(cuota.cuotaKey())) {
                if (cuota.getImporte1().compareTo(BigDecimal.ZERO) > 0
                        && cuota.getVencimiento1().isAfter(Tool.dateAbsoluteArgentina())) {
                    gateway.addDebito(facultadId, tipoChequeraId, chequeraSerieId, serie.getChequeraId(),
                            cuota.getProductoId(), cuota.getAlternativaId(), cuota.getCuotaId(),
                            cuota.getVencimiento1(), lastDebito.getDebitoTipoId(), lastDebito.getCbu(),
                            lastDebito.getNumeroTarjeta(), lastDebito.getObservaciones());
                }
            }
        }
    }

    @Override
    public void track(Long chequeraId) {
        gateway.track(chequeraId);
    }

    @Override
    public List<ChequeraCuotaPagoData> findAllCuotaPagosByChequera(Integer facultadId, Integer tipoChequeraId,
                                                                    Long chequeraSerieId, Integer alternativaId) {
        List<ChequeraCuotaData> cuotas = gateway.findCuotas(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId);
        List<ChequeraPagoData> pagos = gateway.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        return cuotas.stream().map(cuota -> {
            List<ChequeraPagoData> pagosCuota = pagos.stream()
                    .filter(pago -> Objects.equals(pago.getChequeraCuotaId(), cuota.getChequeraCuotaId()))
                    .toList();
            return ChequeraCuotaPagoData.builder()
                    .chequeraCuotaId(cuota.getChequeraCuotaId())
                    .chequeraId(cuota.getChequeraId())
                    .facultadId(cuota.getFacultadId())
                    .tipoChequeraId(cuota.getTipoChequeraId())
                    .chequeraSerieId(cuota.getChequeraSerieId())
                    .productoId(cuota.getProductoId())
                    .alternativaId(cuota.getAlternativaId())
                    .cuotaId(cuota.getCuotaId())
                    .mes(cuota.getMes())
                    .anho(cuota.getAnho())
                    .arancelTipoId(cuota.getArancelTipoId())
                    .vencimiento1(cuota.getVencimiento1())
                    .importe1(cuota.getImporte1())
                    .importe1Original(cuota.getImporte1Original())
                    .vencimiento2(cuota.getVencimiento2())
                    .importe2(cuota.getImporte2())
                    .importe2Original(cuota.getImporte2Original())
                    .vencimiento3(cuota.getVencimiento3())
                    .importe3(cuota.getImporte3())
                    .importe3Original(cuota.getImporte3Original())
                    .codigoBarras(cuota.getCodigoBarras())
                    .i2Of5(cuota.getI2Of5())
                    .pagado(cuota.getPagado())
                    .baja(cuota.getBaja())
                    .manual(cuota.getManual())
                    .compensada(cuota.getCompensada())
                    .tramoId(cuota.getTramoId())
                    .productoNombre(cuota.getProductoNombre() != null ? cuota.getProductoNombre()
                            : gateway.findProductoNombre(cuota.getProductoId()))
                    .producto(cuota.getProducto())
                    .pagos(pagosCuota)
                    .build();
        }).toList();
    }

    @Override
    public ChequeraStatusData constructStatusFromChequera(BigDecimal personaId, Integer facultadId) {
        var persona = gateway.findPersonaById(personaId);
        var lectivo = gateway.findLectivoByFecha(OffsetDateTime.now());
        var facultad = gateway.findFacultad(facultadId);
        var series = gateway.findSeriesByPersonaFacultadLectivo(persona.getPersonaId(), persona.getDocumentoId(),
                facultad.getFacultadId(), lectivo.getLectivoId());
        return ChequeraStatusData.builder()
                .persona(persona)
                .lectivo(lectivo)
                .facultad(facultad)
                .chequeraSeries(series.stream().map(this::constructChequeraData).toList())
                .build();
    }

    public ChequeraSerieDetalleData constructChequeraData(ChequeraSerieData serie) {
        List<ChequeraCuotaData> cuotas = gateway.findCuotasConImporte(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getAlternativaId());
        List<ChequeraPagoData> pagos = gateway.findPagosByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId());
        var facultad = gateway.findFacultad(serie.getFacultadId());
        var tipoChequera = gateway.findTipoChequera(serie.getTipoChequeraId());
        var persona = gateway.findPersona(serie.getPersonaId(), serie.getDocumentoId());
        var domicilio = gateway.findDomicilio(serie.getPersonaId(), serie.getDocumentoId())
                .orElseThrow(() -> new IllegalStateException("Cannot find Domicilio"));
        var lectivo = gateway.findLectivo(serie.getLectivoId());
        var arancelTipo = gateway.findArancelTipo(serie.getArancelTipoId())
                .orElseThrow(() -> new IllegalStateException("Cannot find ArancelTipo " + serie.getArancelTipoId()));
        var geografica = gateway.findGeografica(serie.getGeograficaId())
                .orElseThrow(() -> new IllegalStateException("Cannot find Geografica " + serie.getGeograficaId()));

        List<ChequeraCuotaDetalleData> cuotasDetalle = cuotas.stream().map(cuota -> {
            List<ChequeraPagoData> pagosCuota = pagos.stream()
                    .filter(pago -> Objects.equals(pago.getChequeraCuotaId(), cuota.getChequeraCuotaId()))
                    .toList();
            MercadoPagoContextData context = gateway.findActiveContext(cuota.getChequeraCuotaId()).orElse(null);
            return ChequeraCuotaDetalleData.builder()
                    .cuota(cuota)
                    .productoNombre(gateway.findProductoNombre(cuota.getProductoId()))
                    .pagos(pagosCuota)
                    .mercadoPagoContext(context)
                    .build();
        }).toList();

        return ChequeraSerieDetalleData.builder()
                .serie(serie)
                .facultad(facultad)
                .tipoChequera(tipoChequera)
                .persona(persona)
                .domicilio(domicilio)
                .lectivo(lectivo)
                .arancelTipo(arancelTipo)
                .geografica(geografica)
                .cuotas(cuotasDetalle)
                .build();
    }

    public java.util.Optional<SpoterDataData> findSpoterData(BigDecimal personaId, Integer documentoId,
                                                             Integer facultadId, Integer geograficaId,
                                                             Integer lectivoId) {
        return gateway.findSpoterData(personaId, documentoId, facultadId, geograficaId, lectivoId);
    }

    public ChequeraSerieDetalleData findLastPreData(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        ChequeraSerieData serie = gateway.findLastPreuniversitario(personaId, documentoId, facultadId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot find ChequeraSerie preuniversitaria " + personaId + "/" + documentoId + "/"
                                + facultadId));
        return constructChequeraData(serie);
    }

}
