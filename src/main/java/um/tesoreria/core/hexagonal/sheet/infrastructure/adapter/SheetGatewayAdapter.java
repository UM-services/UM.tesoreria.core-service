package um.tesoreria.core.hexagonal.sheet.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraKeysByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetAllArancelTiposUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraPreunivUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaReportUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in.EnvioFacturacionConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.in.SincronizeUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.compras.facturaPendiente.domain.ports.in.GetFacturasPendientesUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetAllProveedoresUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientosByComprobanteAndFechaRangeUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.IngresoAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.in.IngresoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoPeriodoUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadesFiltradasUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetAllLectivosUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.SincronizarFechaPagoProveedorUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.in.TipoPagoFechaAcreditacionUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetAllDomiciliosByUnifiedsUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.LegajoKeyUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.SyncLegajoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.PersonaKeyQueryUseCase;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.in.PersonaSuspendidoUseCase;
import um.tesoreria.core.hexagonal.sheet.domain.model.SheetData;
import um.tesoreria.core.hexagonal.sheet.domain.ports.out.SheetGateway;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.SheetFacultadClient;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.BajaFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.InscripcionFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.InscriptoCursoResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.LegajoKeyFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PersonaKeyFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreTurnoResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreunivCarreraResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreunivMatricResumenResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreunivResumenResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SheetGatewayAdapter implements SheetGateway {

    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetFacultadesFiltradasUseCase getFacultadesFiltradasUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;
    private final GetAllTipoPagoUseCase getAllTipoPagoUseCase;
    private final IngresoPeriodoUseCase ingresoPeriodoUseCase;
    private final GetAllLectivosUseCase getAllLectivosUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final SincronizeUseCase sincronizeUseCase;
    private final GetCarreraKeysByFacultadIdUseCase getCarreraKeysByFacultadIdUseCase;
    private final GetCarreraByFacultadIdUseCase getCarreraByFacultadIdUseCase;
    private final GetAllTipoChequeraUseCase getAllTipoChequeraUseCase;
    private final GetAllArancelTiposUseCase getAllArancelTiposUseCase;
    private final GetChequeraSerieByFacultadUseCase getChequeraSerieByFacultadUseCase;
    private final GetChequeraSerieByPersonaUseCase getChequeraSerieByPersonaUseCase;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final BajaConsultaUseCase bajaConsultaUseCase;
    private final LegajoKeyUseCase legajoKeyUseCase;
    private final SyncLegajoUseCase syncLegajoUseCase;
    private final GetAllDomiciliosByUnifiedsUseCase getAllDomiciliosByUnifiedsUseCase;
    private final PersonaKeyQueryUseCase personaKeyQueryUseCase;
    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    private final GetProveedorMovimientosByComprobanteAndFechaRangeUseCase getProveedorMovimientosUseCase;
    private final ChequeraPreunivUseCase chequeraPreunivUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final SheetFacultadClient facultadClient;
    private final TipoPagoFechaAcreditacionUseCase tipoPagoFechaAcreditacionUseCase;
    private final IngresoAsientoUseCase ingresoAsientoUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final PersonaSuspendidoUseCase personaSuspendidoUseCase;
    private final ContratoPeriodoUseCase contratoPeriodoUseCase;
    private final FacturacionElectronicaReportUseCase facturacionElectronicaReportUseCase;
    private final EnvioFacturacionConsultaUseCase envioFacturacionConsultaUseCase;
    private final GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final GetAllProveedoresUseCase getAllProveedoresUseCase;
    private final SincronizarFechaPagoProveedorUseCase sincronizarFechaPagoProveedorUseCase;
    private final GetFacturasPendientesUseCase getFacturasPendientesUseCase;

    @Override
    public List<SheetData.FacultadData> findAllFacultades() {
        return getAllFacultadesUseCase.getAll().stream()
                .map(f -> new SheetData.FacultadData(f.getFacultadId(), f.getNombre())).toList();
    }

    @Override
    public List<SheetData.FacultadData> findFacultadesForReport() {
        return getFacultadesFiltradasUseCase.getFacultadesFiltradas().stream()
                .map(f -> new SheetData.FacultadData(f.getFacultadId(), f.getNombre())).toList();
    }

    @Override
    public SheetData.FacultadData findFacultadById(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(f -> new SheetData.FacultadData(f.getFacultadId(), f.getNombre()))
                .orElseThrow(() -> new IllegalStateException("Cannot find Facultad " + facultadId));
    }

    @Override
    public List<SheetData.GeograficaData> findAllGeograficas() {
        return getAllGeograficasUseCase.getAllGeograficas().stream()
                .map(g -> new SheetData.GeograficaData(g.getGeograficaId(), g.getNombre())).toList();
    }

    @Override
    public List<SheetData.TipoPagoData> findAllTiposPago() {
        return getAllTipoPagoUseCase.getAllTipoPago().stream()
                .map(t -> new SheetData.TipoPagoData(t.getTipoPagoId(), t.getNombre())).toList();
    }

    @Override
    public List<SheetData.IngresoPeriodoData> findIngresosByPeriodo(Integer anho, Integer mes) {
        return ingresoPeriodoUseCase.findAllByPeriodo(anho, mes).stream()
                .map(i -> new SheetData.IngresoPeriodoData(i.getFacultadId(), i.getGeograficaId(),
                        i.getTipopagoId(), i.getCantidad(), i.getTotal())).toList();
    }

    @Override
    public List<SheetData.LectivoData> findAllLectivos() {
        return getAllLectivosUseCase.getAllLectivos().stream()
                .map(l -> new SheetData.LectivoData(l.getLectivoId(), l.getNombre())).toList();
    }

    @Override
    public Optional<SheetData.LectivoData> findLectivoById(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId)
                .map(l -> new SheetData.LectivoData(l.getLectivoId(), l.getNombre()));
    }

    @Override
    public void sincronizarCarrera(Integer facultadId) {
        sincronizeUseCase.sincronizeCarrera(facultadId);
    }

    @Override
    public void sincronizarCarreraAlumno(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        sincronizeUseCase.sincronizeCarreraAlumno(facultadId, personaId, documentoId);
    }

    @Override
    public List<SheetData.CarreraKeyData> findCarreraKeysByFacultad(Integer facultadId) {
        return getCarreraKeysByFacultadIdUseCase.getByFacultadId(facultadId).stream()
                .map(c -> new SheetData.CarreraKeyData(c.getUnified(), c.getFacultadId(), c.getPlanId(),
                        c.getCarreraId(), c.getNombre())).toList();
    }

    @Override
    public List<SheetData.TipoChequeraData> findAllTiposChequera() {
        return getAllTipoChequeraUseCase.getAllTipoChequera().stream()
                .map(t -> new SheetData.TipoChequeraData(t.getTipoChequeraId(), t.getNombre(),
                        t.getGeografica() == null ? t.getGeograficaId() : t.getGeografica().getGeograficaId(),
                        t.getGeografica() == null ? null : t.getGeografica().getNombre())).toList();
    }

    @Override
    public List<SheetData.ArancelTipoData> findAllAranceles() {
        return getAllArancelTiposUseCase.getAllArancelTipos().stream()
                .map(a -> new SheetData.ArancelTipoData(a.getArancelTipoId(), a.getDescripcion())).toList();
    }

    private SheetData.ChequeraSerieData mapSerie(um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie s) {
        return new SheetData.ChequeraSerieData(s.getChequeraId(), s.getFacultadId(), s.getTipoChequeraId(),
                s.getChequeraSerieId(), s.getPersonaId(), s.getDocumentoId(), s.getLectivoId(),
                s.getArancelTipoId(), s.getCursoId(), s.getGeograficaId(), s.getFecha(),
                s.getArancelTipo() == null ? null : s.getArancelTipo().getDescripcion(),
                s.getFacultad() == null ? null : s.getFacultad().getNombre(),
                s.getGeografica() == null ? null : s.getGeografica().getNombre(),
                s.getTipoChequera() == null ? null : s.getTipoChequera().getNombre());
    }

    @Override
    public List<SheetData.ChequeraSerieData> findChequeraSeriesByFacultadLectivoTipo(Integer facultadId,
                                                                                     Integer lectivoId,
                                                                                     Integer tipoChequeraId) {
        return getChequeraSerieByFacultadUseCase.getAllByFacultadAndLectivoAndTipo(facultadId, lectivoId,
                tipoChequeraId).stream().map(this::mapSerie).toList();
    }

    @Override
    public List<SheetData.ChequeraSerieData> findChequeraSeriesByLectivoFacultad(Integer lectivoId,
                                                                                 Integer facultadId) {
        return getChequeraSerieByFacultadUseCase.getAllByLectivoAndFacultad(lectivoId, facultadId).stream()
                .map(this::mapSerie).toList();
    }

    @Override
    public List<SheetData.ChequeraSerieData> findChequeraSeriesByPersona(BigDecimal personaId,
                                                                         Integer documentoId) {
        return getChequeraSerieByPersonaUseCase.getAllByPersona(personaId, documentoId).stream()
                .map(this::mapSerie).toList();
    }

    @Override
    public Optional<SheetData.ChequeraSerieData> findChequeraSerieByUnique(Integer facultadId,
                                                                           Integer tipoChequeraId,
                                                                           Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(this::mapSerie);
    }

    @Override
    public List<SheetData.BajaData> findBajasByChequeraIds(List<Long> chequeraIds) {
        return bajaConsultaUseCase.findAllResumenByChequeraIdIn(chequeraIds).stream()
                .map(b -> new SheetData.BajaData(b.bajaId(), b.chequeraId(), b.fecha())).toList();
    }

    @Override
    public List<SheetData.LegajoKeyData> findLegajoKeysByFacultadAndUnifieds(Integer facultadId,
                                                                             List<String> keys) {
        return legajoKeyUseCase.findAllByFacultadIdAndUnifiedIn(facultadId, keys).stream()
                .map(l -> new SheetData.LegajoKeyData(l.getUnified(), l.getLegajoId(), l.getFacultadId(),
                        l.getPlanId(), l.getCarreraId())).toList();
    }

    @Override
    public List<SheetData.LegajoKeyFacultadData> findLegajosFacultadByKeys(Integer facultadId,
                                                                           List<String> keys) {
        return facultadClient.findLegajosFacultad(facultadId, keys).stream()
                .map(this::toLegajoFacultad).toList();
    }

    private SheetData.LegajoKeyFacultadData toLegajoFacultad(LegajoKeyFacultadResponse r) {
        return new SheetData.LegajoKeyFacultadData(r.legajoId(), r.personaId(), r.documentoId(),
                r.facultadId(), r.geograficaId(), r.numerolegajo(), r.lectivoId(), r.fecha(), r.planId(),
                r.carreraId(), r.contrasenha(), r.intercambio(), r.personakey());
    }

    @Override
    public List<SheetData.DomicilioKeyData> findDomiciliosByUnifieds(List<String> keys) {
        return getAllDomiciliosByUnifiedsUseCase.getAllByUnifieds(keys).stream()
                .map(d -> new SheetData.DomicilioKeyData(d.getUnified(), d.getEmailPersonal(),
                        d.getEmailInstitucional(), d.getTelefono(), d.getMovil())).toList();
    }

    @Override
    public List<SheetData.PersonaKeyData> findPersonasByUnifieds(List<String> keys,
                                                                 List<String> sortProperties) {
        return personaKeyQueryUseCase.findAllByUnifiedIn(keys, sortProperties).stream()
                .map(p -> new SheetData.PersonaKeyData(p.getUnified(), p.getUniqueId(), p.getPersonaId(),
                        p.getDocumentoId(), p.getApellido(), p.getNombre())).toList();
    }

    @Override
    public SheetData.DeudaChequeraData calculateDeuda(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId,
                chequeraSerieId).orElse(null);
        var deuda = calculateDeudaUseCase.calculateDeuda(serie == null ? null
                : new CalculateDeudaUseCase.SerieDeuda(
                serie.getPersonaId(), serie.getDocumentoId(), serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getLectivoId(),
                serie.getAlternativaId(), serie.getChequeraId()));
        return new SheetData.DeudaChequeraData(deuda.getDeuda(), deuda.getCuotas(),
                deuda.getVencimiento1(), deuda.getImporte1());
    }

    @Override
    public SheetData.DeudaChequeraData calculateDeudaVacia() {
        var deuda = calculateDeudaUseCase.calculateDeuda(null);
        return new SheetData.DeudaChequeraData(deuda.getDeuda(), deuda.getCuotas(),
                deuda.getVencimiento1(), deuda.getImporte1());
    }

    @Override
    public Optional<SheetData.BajaFacultadData> findBajaFacultad(Integer facultadId, BigDecimal personaId,
                                                                 Integer documentoId, Integer lectivoId) {
        try {
            BajaFacultadResponse r = facultadClient.findBajaFacultad(facultadId, personaId, documentoId,
                    lectivoId);
            return r == null || r.fecha() == null ? Optional.empty()
                    : Optional.of(new SheetData.BajaFacultadData(r.fecha()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public void saveLegajos(List<SheetData.LegajoSaveData> legajos) {
        for (SheetData.LegajoSaveData l : legajos) {
            syncLegajoUseCase.save(l.getLegajoId(), l.getPersonaId(), l.getDocumentoId(), l.getFacultadId(),
                    l.getNumeroLegajo(), l.getFecha(), l.getLectivoId(), l.getPlanId(), l.getCarreraId(),
                    l.getGeograficaId(), l.getContrasenha(),
                    l.getIntercambio() == null ? 0 : l.getIntercambio(),
                    l.getTieneCarrera() == null ? (byte) 1 : l.getTieneCarrera());
        }
    }

    @Override
    public Optional<SheetData.EjercicioData> findEjercicioById(Integer ejercicioId) {
        return getEjercicioByIdUseCase.getEjercicioById(ejercicioId)
                .map(e -> new SheetData.EjercicioData(e.getEjercicioId(), e.getNombre(),
                        e.getFechaInicio(), e.getFechaFinal()));
    }

    @Override
    public List<SheetData.ProveedorMovimientoData> findOrdenesPago(OffsetDateTime desde, OffsetDateTime hasta) {
        return getProveedorMovimientosUseCase.getProveedorMovimientosByComprobanteAndFechaRange(6, desde,
                        hasta).stream()
                .map(m -> new SheetData.ProveedorMovimientoData(m.getNumeroComprobante(),
                        m.getFechaComprobante(), m.getNombreBeneficiario(), m.getImporte(),
                        m.getCancelado(), m.getConcepto(), m.getFechaAnulacion(), m.getGeograficaId()))
                .toList();
    }

    @Override
    public List<SheetData.PreunivMatricResumenData> findPreunivMatricResumen(Integer facultadId,
                                                                            Integer lectivoId) {
        return facultadClient.findPreunivMatricResumen(facultadId, lectivoId).stream()
                .map(r -> new SheetData.PreunivMatricResumenData(r.facultadId(), r.lectivoId(),
                        r.planId(), r.carreraId(), r.geograficaId(), r.turnoId(), r.cantidad())).toList();
    }

    @Override
    public List<SheetData.PreTurnoData> findPreTurnos(Integer facultadId, Integer lectivoId) {
        return facultadClient.findPreTurnos(facultadId, lectivoId).stream()
                .map(r -> new SheetData.PreTurnoData(r.facultadId(), r.lectivoId(), r.geograficaId(),
                        r.turnoId(), r.nombre())).toList();
    }

    @Override
    public List<SheetData.PlanData> findPlanesByFacultad(Integer facultadId) {
        return facultadClient.findPlanes(facultadId).stream()
                .map(p -> new SheetData.PlanData(p.facultadId() + "." + p.planId(), p.nombre()))
                .toList();
    }

    @Override
    public List<SheetData.CarreraData> findCarrerasByFacultad(Integer facultadId) {
        return getCarreraByFacultadIdUseCase.getCarreraByFacultadId(facultadId).stream()
                .map(c -> new SheetData.CarreraData(c.getCarreraKey(), c.getNombre())).toList();
    }

    @Override
    public List<SheetData.ChequeraPreunivData> findChequeraPreunivByFacultadLectivo(Integer facultadId,
                                                                                   Integer lectivoId) {
        return chequeraPreunivUseCase.findAllByFacultadIdAndLectivoId(facultadId, lectivoId).stream()
                .map(c -> new SheetData.ChequeraPreunivData(c.getChequeraId(), c.getFacultadId(),
                        c.getTipoChequeraId(), c.getChequeraSerieId(), c.getLectivoId(),
                        c.getGeograficaId(), c.getArancelTipoId(), c.getPersonaId(),
                        c.getDocumentoId(), c.getPersonaKey(), c.getFacultadNombre(),
                        c.getGeograficaNombre(), c.getPersonaApellido(), c.getPersonaNombre()))
                .toList();
    }

    @Override
    public List<SheetData.ChequeraPreunivData> findChequeraPreunivByFacultadLectivoGeograficaKeys(
            Integer facultadId, Integer lectivoId, Integer geograficaId, List<String> keys) {
        return chequeraPreunivUseCase
                .findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonakeyIn(facultadId, lectivoId,
                        geograficaId, keys).stream()
                .map(c -> new SheetData.ChequeraPreunivData(c.getChequeraId(), c.getFacultadId(),
                        c.getTipoChequeraId(), c.getChequeraSerieId(), c.getLectivoId(),
                        c.getGeograficaId(), c.getArancelTipoId(), c.getPersonaId(),
                        c.getDocumentoId(), c.getPersonaKey(), c.getFacultadNombre(),
                        c.getGeograficaNombre(), c.getPersonaApellido(), c.getPersonaNombre()))
                .toList();
    }

    @Override
    public List<SheetData.PreunivCarreraData> findPreunivCarrerasByCarrera(Integer facultadId,
                                                                           Integer lectivoId,
                                                                           Integer geograficaId,
                                                                           Integer turnoId, Integer planId,
                                                                           Integer carreraId) {
        return facultadClient.findPreunivCarrerasByCarrera(facultadId, lectivoId, geograficaId, turnoId,
                        planId, carreraId).stream().map(this::mapPreunivCarrera).toList();
    }

    @Override
    public List<SheetData.PreunivCarreraData> findPreunivCarrerasByLectivo(Integer facultadId,
                                                                           Integer lectivoId) {
        return facultadClient.findPreunivCarrerasByLectivo(facultadId, lectivoId).stream()
                .map(this::mapPreunivCarrera).toList();
    }

    private SheetData.PreunivCarreraData mapPreunivCarrera(PreunivCarreraResponse r) {
        return new SheetData.PreunivCarreraData(r.preinscripcionId(), r.facultadId(), r.lectivoId(),
                r.geograficaId(), r.turnoId(), r.personaId(), r.documentoId(), r.planId(), r.carreraId());
    }

    @Override
    public List<SheetData.PreunivResumenData> findPreunivResumen(Integer facultadId, Integer lectivoId) {
        return facultadClient.findPreunivResumen(facultadId, lectivoId).stream()
                .map(r -> new SheetData.PreunivResumenData(r.facultadId(), r.lectivoId(), r.planId(),
                        r.carreraId(), r.geograficaId(), r.turnoId(), r.cantidad())).toList();
    }

    @Override
    public List<SheetData.PersonaKeyFacultadData> findPersonasFacultadByUnifieds(Integer facultadId,
                                                                                 List<String> keys) {
        return facultadClient.findPersonasFacultad(facultadId, keys).stream()
                .map(this::toPersonaFacultad).toList();
    }

    private SheetData.PersonaKeyFacultadData toPersonaFacultad(PersonaKeyFacultadResponse r) {
        return new SheetData.PersonaKeyFacultadData(r.uniqueId(), r.personaId(), r.documentoId(),
                r.apellido(), r.nombre(), r.sexo(), r.profesionId(), r.mascara(), r.unified());
    }

    @Override
    public List<SheetData.InscripcionFacultadData> findInscripcionesByLectivo(Integer facultadId,
                                                                              Integer lectivoId) {
        return facultadClient.findInscripciones(facultadId, lectivoId).stream()
                .map(this::toInscripcion).toList();
    }

    private SheetData.InscripcionFacultadData toInscripcion(InscripcionFacultadResponse r) {
        return new SheetData.InscripcionFacultadData(r.facultadId(), r.personaId(), r.documentoId(),
                r.lectivoId(), r.fecha(), r.curso(), r.planId(), r.carreraId(), r.geograficaId());
    }

    @Override
    public List<SheetData.InscriptoCursoData> findInscriptosCursoByLectivo(Integer facultadId,
                                                                           Integer lectivoId) {
        return facultadClient.findInscriptosCurso(facultadId, lectivoId).stream()
                .map(this::toInscriptoCurso).toList();
    }

    private SheetData.InscriptoCursoData toInscriptoCurso(InscriptoCursoResponse r) {
        return new SheetData.InscriptoCursoData(r.facultadId(), r.planId(), r.carreraId(), r.curso(),
                r.geograficaId(), r.provisoria(), r.cantidad(), r.bajas(), r.egresos());
    }

    @Override
    public List<SheetData.TipoPagoAcreditacionData> findTipoPagoAcreditacionesByFecha(OffsetDateTime fecha) {
        return tipoPagoFechaAcreditacionUseCase.findAllByFechaAcreditacion(fecha).stream()
                .map(a -> new SheetData.TipoPagoAcreditacionData(a.getTipoPagoId())).toList();
    }

    @Override
    public Optional<SheetData.IngresoAsientoData> findIngresoAsientoByUnique(OffsetDateTime fecha,
                                                                             Integer tipoPagoId) {
        try {
            var asiento = ingresoAsientoUseCase.findByUnique(fecha, tipoPagoId);
            return Optional.of(new SheetData.IngresoAsientoData(asiento.getFechaContable(),
                    asiento.getOrdenContable()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<SheetData.CuentaMovimientoData> findCuentaMovimientosByAsiento(OffsetDateTime fecha,
                                                                               Integer orden,
                                                                               Integer itemDesde,
                                                                               Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fecha, orden, itemDesde, debita).stream()
                .map(m -> new SheetData.CuentaMovimientoData(m.getComprobanteId(), m.getDebita(),
                        m.getImporte())).toList();
    }

    @Override
    public List<SheetData.PersonaSuspendidoData> findPersonasSuspendidasBySede(Integer facultadId,
                                                                               Integer geograficaId) {
        return personaSuspendidoUseCase.findAllBySede(facultadId, geograficaId).stream()
                .map(p -> new SheetData.PersonaSuspendidoData(p.getPersonaSuspendidoId(),
                        p.getPersonaId(), p.getDocumentoId())).toList();
    }

    @Override
    public void deletePersonaSuspendido(Long personaSuspendidoId) {
        personaSuspendidoUseCase.delete(personaSuspendidoId);
    }

    @Override
    public List<SheetData.ContratoPeriodoData> findContratosPeriodoByPeriodo(Integer anho, Integer mes) {
        return contratoPeriodoUseCase.findAllByPeriodo(anho, mes).stream().map(c -> {
            var contrato = c.getContrato();
            var persona = contrato == null ? null : contrato.getPersona();
            var facultad = contrato == null ? null : contrato.getFacultad();
            var geografica = contrato == null ? null : contrato.getGeografica();
            return new SheetData.ContratoPeriodoData(persona == null ? null : persona.getPersonaId(),
                    persona == null ? null : persona.getApellidoNombre(),
                    persona == null ? null : persona.getCuit(),
                    facultad == null ? null : facultad.getNombre(),
                    geografica == null ? null : geografica.getNombre(),
                    contrato == null ? null : contrato.getDesde(),
                    contrato == null ? null : contrato.getHasta());
        }).toList();
    }

    @Override
    public List<SheetData.FacturacionElectronicaData> findFacturacionesByPeriodo(OffsetDateTime desde,
                                                                                 OffsetDateTime hasta) {
        return facturacionElectronicaReportUseCase.findAllByPeriodo(desde, hasta).stream()
                .map(f -> new SheetData.FacturacionElectronicaData(f.getFacturacionElectronicaId(),
                        f.getChequeraPagoId(), f.getComprobanteId(), f.getFechaRecibo(),
                        f.getNumeroComprobante(), f.getCuit(), f.getApellido(), f.getNombre(),
                        f.getCondicionIva(), f.getImporte(), f.getCae(), f.getFechaVencimientoCae()))
                .toList();
    }

    @Override
    public List<SheetData.EnvioFacturacionData> findEnviosByFacturacionIds(List<Long> ids) {
        return envioFacturacionConsultaUseCase.findByFacturacionElectronicaIds(ids).stream()
                .map(e -> new SheetData.EnvioFacturacionData(e.getFacturacionElectronicaId(),
                        e.getEstado() == null ? null : e.getEstado().name())).toList();
    }

    @Override
    public Optional<SheetData.ChequeraPagoData> findChequeraPagoById(Long chequeraPagoId) {
        return getChequeraPagoByIdUseCase.getChequeraPagoById(chequeraPagoId).map(p -> {
            var cuota = p.getChequeraCuota();
            return new SheetData.ChequeraPagoData(p.getChequeraPagoId(), p.getFacultadId(),
                    p.getTipoChequeraId(), p.getChequeraSerieId(), p.getFecha(),
                    cuota == null ? null : cuota.getMes(), cuota == null ? null : cuota.getAnho());
        });
    }

    @Override
    public Optional<SheetData.ComprobanteData> findComprobanteById(Integer comprobanteId) {
        return getComprobanteByIdUseCase.getComprobanteById(comprobanteId)
                .map(c -> new SheetData.ComprobanteData(c.getDescripcion(), c.getPuntoVenta()));
    }

    @Override
    public List<SheetData.ProveedorData> findAllProveedores() {
        return getAllProveedoresUseCase.getAllProveedores().stream().map(p -> new SheetData.ProveedorData(
                p.getProveedorId(), p.getCuit(), p.getNombreFantasia(), p.getRazonSocial(),
                p.getOrdenCheque(), p.getDomicilio(), p.getTelefono(), p.getFax(), p.getCelular(),
                p.getEmail(), p.getEmailInterno(), p.getNumeroCuenta(),
                p.getCuenta() == null ? null : p.getCuenta().getNombre(), p.getHabilitado(), p.getCbu()))
                .toList();
    }

    @Override
    public void sincronizarFechaPagoProveedores() {
        sincronizarFechaPagoProveedorUseCase.sincronizarFechaPago();
    }

    @Override
    public List<SheetData.FacturaPendienteData> findFacturasPendientes(OffsetDateTime desde,
                                                                       OffsetDateTime hasta) {
        return getFacturasPendientesUseCase.getFacturasPendientes(desde, hasta).stream()
                .map(f -> new SheetData.FacturaPendienteData(f.getRazonSocial(), f.getCuit(),
                        f.getCbu(), f.getFechaComprobante(), f.getComprobante(), f.getPrefijo(),
                        f.getNumeroComprobante(), f.getImporteFactura(), f.getImportePagado(),
                        f.getFechaVencimiento(), f.getObservaciones())).toList();
    }
}
