package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.EmisionChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieAltasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieIncompletasUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieAltaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieIncompletaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionSerieGateway;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EmisionSerieGatewayAdapter implements EmisionSerieGateway {

    private final GetChequeraSerieByPersonaUseCase getChequeraSerieByPersonaUseCase;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;
    private final EmisionChequeraSerieUseCase emisionChequeraSerieUseCase;
    private final GetChequeraSerieAltasUseCase getChequeraSerieAltasUseCase;
    private final GetChequeraSerieIncompletasUseCase getChequeraSerieIncompletasUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;

    @Override
    public List<SerieEmision> seriesByPersonaLectivo(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return getChequeraSerieByPersonaUseCase.getAllByPersonaLectivo(personaId, documentoId, lectivoId).stream()
                .map(serie -> {
                    var tipo = serie.getTipoChequeraId() == null ? null
                            : getTipoChequeraByIdUseCase.getTipoChequeraById(serie.getTipoChequeraId()).orElse(null);
                    return SerieEmision.builder()
                            .chequeraId(serie.getChequeraId())
                            .facultadId(serie.getFacultadId())
                            .facultadNombre(serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                            .tipoChequeraId(serie.getTipoChequeraId())
                            .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                            .chequeraSerieId(serie.getChequeraSerieId())
                            .claseChequeraId(tipo == null ? null : tipo.getClaseChequeraId())
                            .geograficaId(serie.getGeograficaId() != null ? serie.getGeograficaId()
                                    : tipo == null ? null : tipo.getGeograficaId())
                            .geograficaNombre(serie.getGeografica() == null ? null : serie.getGeografica().getNombre())
                            .arancelTipoId(serie.getArancelTipoId())
                            .arancelTipoDescripcion(serie.getArancelTipo() == null ? null
                                    : serie.getArancelTipo().getDescripcion())
                            .alternativaId(serie.getAlternativaId())
                            .cursoId(serie.getCursoId())
                            .becaPorcentaje(serie.getBecaPorcentaje())
                            .becaResolucion(serie.getBecaResolucion())
                            .becaFecha(serie.getBecaFecha())
                            .becaUserId(serie.getBecaUserId())
                            .fecha(serie.getFecha())
                            .ultimoEnvio(serie.getUltimoEnvio())
                            .enviado(serie.getEnviado())
                            .retenida(serie.getRetenida())
                            .personaId(serie.getPersonaId())
                            .documentoId(serie.getDocumentoId())
                            .lectivoId(serie.getLectivoId())
                            .hpum(serie.getHpum())
                            .cuotasPagadas(serie.getCuotasPagadas())
                            .algoPagado(serie.getAlgoPagado())
                            .tipoImpresionId(serie.getTipoImpresionId())
                            .usuarioId(serie.getUsuarioId())
                            .asentado(serie.getAsentado())
                            .observaciones(serie.getObservaciones())
                            .flagPayperTic(serie.getFlagPayperTic())
                            .version(serie.getVersion())
                            .build();
                })
                .toList();
    }

    @Override
    public SerieEmision serieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe la serie " + facultadId + "." + tipoChequeraId + "." + chequeraSerieId));
        var tipo = serie.getTipoChequeraId() == null ? null
                : getTipoChequeraByIdUseCase.getTipoChequeraById(serie.getTipoChequeraId()).orElse(null);
        return SerieEmision.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .facultadNombre(serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                .tipoChequeraId(serie.getTipoChequeraId())
                .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                .chequeraSerieId(serie.getChequeraSerieId())
                .claseChequeraId(tipo == null ? null : tipo.getClaseChequeraId())
                .geograficaId(serie.getGeograficaId() != null ? serie.getGeograficaId()
                        : tipo == null ? null : tipo.getGeograficaId())
                .geograficaNombre(serie.getGeografica() == null ? null : serie.getGeografica().getNombre())
                .arancelTipoId(serie.getArancelTipoId())
                .arancelTipoDescripcion(serie.getArancelTipo() == null ? null
                        : serie.getArancelTipo().getDescripcion())
                .alternativaId(serie.getAlternativaId())
                .cursoId(serie.getCursoId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .fecha(serie.getFecha())
                .ultimoEnvio(serie.getUltimoEnvio())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .hpum(serie.getHpum())
                .cuotasPagadas(serie.getCuotasPagadas())
                .algoPagado(serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .usuarioId(serie.getUsuarioId())
                .asentado(serie.getAsentado())
                .observaciones(serie.getObservaciones())
                .flagPayperTic(serie.getFlagPayperTic())
                .version(serie.getVersion())
                .build();
    }

    @Override
    public SerieEmision serieByChequeraId(Long chequeraId) {
        var serie = getChequeraSerieByIdUseCase.getById(chequeraId)
                .orElseThrow(() -> new IllegalStateException("No existe la chequera " + chequeraId));
        var tipo = serie.getTipoChequeraId() == null ? null
                : getTipoChequeraByIdUseCase.getTipoChequeraById(serie.getTipoChequeraId()).orElse(null);
        return SerieEmision.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .facultadNombre(serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                .tipoChequeraId(serie.getTipoChequeraId())
                .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                .chequeraSerieId(serie.getChequeraSerieId())
                .claseChequeraId(tipo == null ? null : tipo.getClaseChequeraId())
                .geograficaId(serie.getGeograficaId() != null ? serie.getGeograficaId()
                        : tipo == null ? null : tipo.getGeograficaId())
                .geograficaNombre(serie.getGeografica() == null ? null : serie.getGeografica().getNombre())
                .arancelTipoId(serie.getArancelTipoId())
                .arancelTipoDescripcion(serie.getArancelTipo() == null ? null
                        : serie.getArancelTipo().getDescripcion())
                .alternativaId(serie.getAlternativaId())
                .cursoId(serie.getCursoId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .fecha(serie.getFecha())
                .ultimoEnvio(serie.getUltimoEnvio())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .hpum(serie.getHpum())
                .cuotasPagadas(serie.getCuotasPagadas())
                .algoPagado(serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .usuarioId(serie.getUsuarioId())
                .asentado(serie.getAsentado())
                .observaciones(serie.getObservaciones())
                .flagPayperTic(serie.getFlagPayperTic())
                .version(serie.getVersion())
                .build();
    }

    @Override
    public SerieEmision crear(SerieEmision datos) {
        var serie = emisionChequeraSerieUseCase.crear(toDatos(datos));
        var tipo = serie.getTipoChequeraId() == null ? null
                : getTipoChequeraByIdUseCase.getTipoChequeraById(serie.getTipoChequeraId()).orElse(null);
        return SerieEmision.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .facultadNombre(serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                .tipoChequeraId(serie.getTipoChequeraId())
                .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                .chequeraSerieId(serie.getChequeraSerieId())
                .claseChequeraId(tipo == null ? null : tipo.getClaseChequeraId())
                .geograficaId(serie.getGeograficaId() != null ? serie.getGeograficaId()
                        : tipo == null ? null : tipo.getGeograficaId())
                .geograficaNombre(serie.getGeografica() == null ? null : serie.getGeografica().getNombre())
                .arancelTipoId(serie.getArancelTipoId())
                .arancelTipoDescripcion(serie.getArancelTipo() == null ? null
                        : serie.getArancelTipo().getDescripcion())
                .alternativaId(serie.getAlternativaId())
                .cursoId(serie.getCursoId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .fecha(serie.getFecha())
                .ultimoEnvio(serie.getUltimoEnvio())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .hpum(serie.getHpum())
                .cuotasPagadas(serie.getCuotasPagadas())
                .algoPagado(serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .usuarioId(serie.getUsuarioId())
                .asentado(serie.getAsentado())
                .observaciones(serie.getObservaciones())
                .flagPayperTic(serie.getFlagPayperTic())
                .version(serie.getVersion())
                .build();
    }

    @Override
    public SerieEmision actualizar(SerieEmision datos) {
        var serie = emisionChequeraSerieUseCase.actualizar(datos.getChequeraId(), toDatos(datos));
        var tipo = serie.getTipoChequeraId() == null ? null
                : getTipoChequeraByIdUseCase.getTipoChequeraById(serie.getTipoChequeraId()).orElse(null);
        return SerieEmision.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .facultadNombre(serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                .tipoChequeraId(serie.getTipoChequeraId())
                .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                .chequeraSerieId(serie.getChequeraSerieId())
                .claseChequeraId(tipo == null ? null : tipo.getClaseChequeraId())
                .geograficaId(serie.getGeograficaId() != null ? serie.getGeograficaId()
                        : tipo == null ? null : tipo.getGeograficaId())
                .geograficaNombre(serie.getGeografica() == null ? null : serie.getGeografica().getNombre())
                .arancelTipoId(serie.getArancelTipoId())
                .arancelTipoDescripcion(serie.getArancelTipo() == null ? null
                        : serie.getArancelTipo().getDescripcion())
                .alternativaId(serie.getAlternativaId())
                .cursoId(serie.getCursoId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .fecha(serie.getFecha())
                .ultimoEnvio(serie.getUltimoEnvio())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .hpum(serie.getHpum())
                .cuotasPagadas(serie.getCuotasPagadas())
                .algoPagado(serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .usuarioId(serie.getUsuarioId())
                .asentado(serie.getAsentado())
                .observaciones(serie.getObservaciones())
                .flagPayperTic(serie.getFlagPayperTic())
                .version(serie.getVersion())
                .build();
    }

    @Override
    public List<SerieAltaEmision> altas(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return getChequeraSerieAltasUseCase.getAllAltas(lectivoId, facultadId, geograficaId).stream()
                .map(alta -> new SerieAltaEmision(alta.getChequeraId(), alta.getFacultadId(),
                        alta.getTipoChequeraId(), alta.getChequeraSerieId(), alta.getPersonaId(),
                        alta.getDocumentoId(), alta.getLectivoId(), alta.getArancelTipoId(), alta.getCursoId(),
                        alta.getAlternativaId(), alta.getEnviado(), alta.getPersonaApellido(),
                        alta.getPersonaNombre()))
                .toList();
    }

    @Override
    public List<SerieIncompletaEmision> incompletas(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                                    Integer claseChequeraId) {
        return getChequeraSerieIncompletasUseCase.getAllIncompletas(lectivoId, facultadId, geograficaId,
                        claseChequeraId).stream()
                .map(serie -> new SerieIncompletaEmision(serie.getChequeraId(), serie.getFacultadId(),
                        serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getPersonaId(),
                        serie.getDocumentoId(), serie.getEnviado() == null ? null : serie.getEnviado().intValue(),
                        serie.getPersona() == null ? null : serie.getPersona().getApellido(),
                        serie.getPersona() == null ? null : serie.getPersona().getNombre()))
                .toList();
    }

    private EmisionChequeraSerieUseCase.DatosSerie toDatos(SerieEmision datos) {
        return new EmisionChequeraSerieUseCase.DatosSerie(
                datos.getFacultadId(), datos.getTipoChequeraId(), datos.getChequeraSerieId(),
                datos.getPersonaId(), datos.getDocumentoId(), datos.getLectivoId(),
                datos.getArancelTipoId(), datos.getCursoId(), datos.getGeograficaId(), datos.getFecha(),
                datos.getAlternativaId(), datos.getUsuarioId(), datos.getHpum(), datos.getBecaPorcentaje(),
                datos.getBecaResolucion(), datos.getBecaFecha(), datos.getBecaUserId(), datos.getCuotasPagadas(),
                datos.getAlgoPagado(), datos.getRetenida(), datos.getAsentado(), datos.getObservaciones(),
                datos.getTipoImpresionId(), datos.getFlagPayperTic(), datos.getEnviado(), datos.getVersion());
    }
}
