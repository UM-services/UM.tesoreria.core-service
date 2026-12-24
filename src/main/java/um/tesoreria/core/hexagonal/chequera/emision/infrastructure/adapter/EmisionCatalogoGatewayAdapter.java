package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.ports.in.FindByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetAllArancelTiposUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetAllHabilitadosUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ArancelTipoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ClaseChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FacultadEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.GeograficaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoCuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PlantillaArancelEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByFacultadLectivoTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.GetLectivoCuotasByFacultadLectivoTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.in.PlantillaArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraLectivoSedeUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetAllLectivosUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByFechaUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmisionCatalogoGatewayAdapter implements EmisionCatalogoGateway {

    private final GetAllTipoChequeraUseCase getAllTipoChequeraUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetAllClaseChequeraUseCase getAllClaseChequeraUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetAllLectivosUseCase getAllLectivosUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetLectivoByFechaUseCase getLectivoByFechaUseCase;
    private final GetAllArancelTiposUseCase getAllArancelTiposUseCase;
    private final GetAllHabilitadosUseCase getAllHabilitadosUseCase;
    private final GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    private final FindByUniqueUseCase findByUniqueUseCase;
    private final GetLectivoCuotasByFacultadLectivoTipoUseCase getLectivoCuotasByFacultadLectivoTipoUseCase;
    private final GetLectivoAlternativaByFacultadLectivoTipoUseCase getLectivoAlternativaByFacultadLectivoTipoUseCase;
    private final PlantillaArancelUseCase plantillaArancelUseCase;
    private final TipoChequeraLectivoSedeUseCase tipoChequeraLectivoSedeUseCase;

    @Override
    public List<TipoChequeraEmision> tiposChequera() {
        return getAllTipoChequeraUseCase.getAllTipoChequera().stream()
                .map(tipo -> TipoChequeraEmision.builder()
                        .tipoChequeraId(tipo.getTipoChequeraId())
                        .nombre(tipo.getNombre())
                        .geograficaId(tipo.getGeograficaId())
                        .claseChequeraId(tipo.getClaseChequeraId())
                        .emailCopia(tipo.getEmailCopia())
                        .build())
                .toList();
    }

    @Override
    public Optional<TipoChequeraEmision> findTipoChequera(Integer tipoChequeraId) {
        return getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .map(tipo -> TipoChequeraEmision.builder()
                        .tipoChequeraId(tipo.getTipoChequeraId())
                        .nombre(tipo.getNombre())
                        .geograficaId(tipo.getGeograficaId())
                        .claseChequeraId(tipo.getClaseChequeraId())
                        .emailCopia(tipo.getEmailCopia())
                        .build());
    }

    @Override
    public List<ClaseChequeraEmision> clasesChequera() {
        return getAllClaseChequeraUseCase.getAllClaseChequera().stream()
                .map(clase -> new ClaseChequeraEmision(clase.getClaseChequeraId(), clase.getNombre()))
                .toList();
    }

    @Override
    public List<FacultadEmision> facultades() {
        return getAllFacultadesUseCase.getAll().stream()
                .map(facultad -> new FacultadEmision(facultad.getFacultadId(), facultad.getNombre()))
                .toList();
    }

    @Override
    public Optional<String> facultadNombre(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId).map(facultad -> facultad.getNombre());
    }

    @Override
    public List<GeograficaEmision> geograficas() {
        return getAllGeograficasUseCase.getAllGeograficas().stream()
                .map(geografica -> new GeograficaEmision(geografica.getGeograficaId(), geografica.getNombre()))
                .toList();
    }

    @Override
    public Optional<String> geograficaNombre(Integer geograficaId) {
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId).map(geografica -> geografica.getNombre());
    }

    @Override
    public List<LectivoEmision> lectivos() {
        return getAllLectivosUseCase.getAllLectivos().stream()
                .map(lectivo -> new LectivoEmision(lectivo.getLectivoId(), lectivo.getNombre()))
                .toList();
    }

    @Override
    public Optional<String> lectivoNombre(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId).map(lectivo -> lectivo.getNombre());
    }

    @Override
    public Optional<Integer> lectivoIdByFecha(OffsetDateTime fecha) {
        return getLectivoByFechaUseCase.getLectivoByFecha(fecha).map(lectivo -> lectivo.getLectivoId());
    }

    @Override
    public List<ArancelTipoEmision> aranceles(boolean soloHabilitados) {
        var tipos = soloHabilitados ? getAllHabilitadosUseCase.getAllHabilitados()
                : getAllArancelTiposUseCase.getAllArancelTipos();
        return tipos.stream()
                .map(tipo -> ArancelTipoEmision.builder()
                        .arancelTipoId(tipo.getArancelTipoId())
                        .nombre(tipo.getDescripcion())
                        .build())
                .toList();
    }

    @Override
    public Optional<ArancelTipoEmision> findArancelTipo(Integer arancelTipoId) {
        return getArancelTipoByIdUseCase.getArancelTipoById(arancelTipoId)
                .map(tipo -> ArancelTipoEmision.builder()
                        .arancelTipoId(tipo.getArancelTipoId())
                        .nombre(tipo.getDescripcion())
                        .build());
    }

    @Override
    public BigDecimal porcentajeArancel(Integer arancelTipoId, Integer productoId) {
        var porcentaje = findByUniqueUseCase.findByUnique(arancelTipoId, productoId);
        return porcentaje == null ? null : porcentaje.getPorcentaje();
    }

    @Override
    public List<LectivoCuotaEmision> diseno(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return getLectivoCuotasByFacultadLectivoTipoUseCase
                .getLectivoCuotasByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId)
                .stream()
                .map(cuota -> LectivoCuotaEmision.builder()
                        .lectivoCuotaId(cuota.getLectivoCuotaId())
                        .facultadId(cuota.getFacultadId())
                        .lectivoId(cuota.getLectivoId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(cuota.getMes())
                        .anho(cuota.getAnho())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(cuota.getImporte1())
                        .vencimiento2(cuota.getVencimiento2())
                        .importe2(cuota.getImporte2())
                        .vencimiento3(cuota.getVencimiento3())
                        .importe3(cuota.getImporte3())
                        .tramoId(cuota.getTramoId())
                        .build())
                .toList();
    }

    @Override
    public List<um.tesoreria.core.hexagonal.chequera.emision.domain.model.AlternativaEmision> alternativas(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return getLectivoAlternativaByFacultadLectivoTipoUseCase
                .getLectivoAlternativaByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId)
                .stream()
                .map(alternativa -> um.tesoreria.core.hexagonal.chequera.emision.domain.model.AlternativaEmision.builder()
                        .alternativaId(alternativa.getAlternativaId())
                        .productoId(alternativa.getProductoId())
                        .titulo(alternativa.getTitulo())
                        .cuotas(alternativa.getCuotas())
                        .descuentoPagoTermino(alternativa.getDescuentoPagoTermino())
                        .build())
                .toList();
    }

    @Override
    public List<PlantillaArancelEmision> plantilla(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                                   Integer arancelTipoId) {
        return plantillaArancelUseCase.findAllByPlantilla(facultadId, lectivoId, tipoChequeraId, arancelTipoId)
                .stream()
                .map(fila -> PlantillaArancelEmision.builder()
                        .facultadId(fila.getFacultadId())
                        .lectivoId(fila.getLectivoId())
                        .tipoChequeraId(fila.getTipochequeraId())
                        .arancelTipoId(fila.getAranceltipoId())
                        .productoId(fila.getProductoId())
                        .alternativaId(fila.getAlternativaId())
                        .cuotaId(fila.getCuotaId())
                        .mes(fila.getMes())
                        .anho(fila.getAnho())
                        .porcentaje(fila.getPorcentaje())
                        .vencimiento1(fila.getVencimiento1())
                        .importe1(fila.getImporte1())
                        .importe1original(fila.getImporte1original())
                        .vencimiento2(fila.getVencimiento2())
                        .importe2(fila.getImporte2())
                        .importe2original(fila.getImporte2original())
                        .vencimiento3(fila.getVencimiento3())
                        .importe3(fila.getImporte3())
                        .importe3original(fila.getImporte3original())
                        .build())
                .toList();
    }

    @Override
    public List<TipoChequeraEmision> tiposReferencia(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return tipoChequeraLectivoSedeUseCase.findAllByDisenho(facultadId, lectivoId, geograficaId).stream()
                .map(tipo -> TipoChequeraEmision.builder()
                        .tipoChequeraId(tipo.getTipoChequeraId())
                        .nombre(tipo.getNombre())
                        .geograficaId(tipo.getGeograficaId())
                        .claseChequeraId(tipo.getClaseChequeraId())
                        .sede(tipo.getSede())
                        .build())
                .toList();
    }
}
