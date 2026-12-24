package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SaveAllChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllPendientesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.AlternativaChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.AlternativaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaPendiente;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.DeudaCalculada;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.TotalChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.TotalLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.CreateChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.GetLastChequeraImpresionCabeceraByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByFacultadLectivoTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.GetLectivoCuotasByTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraByClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.in.GetUsuarioChequeraClaseChequerasByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.in.GetUsuarioChequeraFacultadesByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.in.GetUsuarioChequeraGeograficasByUserIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraSerieGatewayAdapter implements ChequeraSerieGateway {

    private final ObjectProvider<BajaConsultaUseCase> bajaConsultaUseCaseProvider;
    private final ObjectProvider<FindAllPendientesUseCase> findAllPendientesUseCaseProvider;
    private final ObjectProvider<CalculateDeudaUseCase> calculateDeudaUseCaseProvider;
    private final ObjectProvider<GetUsuarioChequeraFacultadesByUserIdUseCase> getFacultadByUserIdUseCaseProvider;
    private final ObjectProvider<GetUsuarioChequeraGeograficasByUserIdUseCase> getGeograficaByUserIdUseCaseProvider;
    private final ObjectProvider<GetUsuarioChequeraClaseChequerasByUserIdUseCase> getClaseChequeraByUserIdUseCaseProvider;
    private final ObjectProvider<GetAllTipoChequeraByClaseChequeraUseCase> getAllTipoChequeraByClaseChequeraUseCaseProvider;
    private final ObjectProvider<GetLastChequeraImpresionCabeceraByUniqueUseCase> getLastImpresionCabeceraUseCaseProvider;
    private final ObjectProvider<ChequeraDebitoUseCase> chequeraDebitoUseCaseProvider;
    private final ObjectProvider<LectivoTotalUseCase> lectivoTotalUseCaseProvider;
    private final ObjectProvider<CreateChequeraTotalUseCase> createChequeraTotalUseCaseProvider;
    private final ObjectProvider<GetLectivoAlternativaByFacultadLectivoTipoUseCase> getLectivoAlternativaUseCaseProvider;
    private final ObjectProvider<SaveAllChequeraAlternativaUseCase> saveAllChequeraAlternativaUseCaseProvider;
    private final ObjectProvider<GetLectivoCuotasByTipoUseCase> getLectivoCuotasByTipoUseCaseProvider;
    private final ObjectProvider<SaveAllChequeraCuotasUseCase> saveAllChequeraCuotasUseCaseProvider;

    @Override
    public Optional<OffsetDateTime> findBajaFecha(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return bajaConsultaUseCaseProvider.getObject().findDatosByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(datos -> datos.fecha());
    }

    @Override
    public List<Long> findBajaChequeraIds(List<Long> chequeraIds) {
        return bajaConsultaUseCaseProvider.getObject().findAllResumenByChequeraIdIn(chequeraIds).stream()
                .map(resumen -> resumen.chequeraId())
                .toList();
    }

    @Override
    public List<CuotaPendiente> findCuotasPendientes(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId) {
        return findAllPendientesUseCaseProvider.getObject().findAllPendientes(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream()
                .map(cuota -> new CuotaPendiente(cuota.getImporte1()))
                .toList();
    }

    @Override
    public DeudaCalculada calcularDeuda(ChequeraSerie chequera) {
        var deuda = calculateDeudaUseCaseProvider.getObject().calculateDeuda(new CalculateDeudaUseCase.SerieDeuda(
                chequera.getPersonaId(), chequera.getDocumentoId(), chequera.getFacultadId(),
                chequera.getTipoChequeraId(), chequera.getChequeraSerieId(), chequera.getLectivoId(),
                chequera.getAlternativaId(), chequera.getChequeraId()));
        return new DeudaCalculada(deuda.getDeuda(), deuda.getCuotas());
    }

    @Override
    public List<Integer> findFacultadIdsByUserId(Long userId) {
        return getFacultadByUserIdUseCaseProvider.getObject().getByUserId(userId).stream()
                .map(facultad -> facultad.getFacultadId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    @Override
    public List<Integer> findGeograficaIdsByUserId(Long userId) {
        return getGeograficaByUserIdUseCaseProvider.getObject().getByUserId(userId).stream()
                .map(geografica -> geografica.getGeograficaId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    @Override
    public List<Integer> findClaseChequeraIdsByUserId(Long userId) {
        return getClaseChequeraByUserIdUseCaseProvider.getObject().getByUserId(userId).stream()
                .map(clase -> clase.getClaseChequeraId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    @Override
    public List<Integer> findTipoChequeraIdsByClaseChequeraIds(List<Integer> claseChequeraIds) {
        return getAllTipoChequeraByClaseChequeraUseCaseProvider.getObject().getAllTipoChequeraByClaseChequeraIds(claseChequeraIds)
                .stream()
                .map(tipo -> tipo.getTipoChequeraId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    @Override
    public List<Integer> findTipoChequeraIdsByClaseChequera(Integer claseChequeraId) {
        return getAllTipoChequeraByClaseChequeraUseCaseProvider.getObject().getAllTipoChequeraByClaseChequera(claseChequeraId)
                .stream()
                .map(tipo -> tipo.getTipoChequeraId())
                .toList();
    }

    @Override
    public Optional<OffsetDateTime> findUltimoEnvio(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getLastImpresionCabeceraUseCaseProvider.getObject()
                .getLastChequeraImpresionCabeceraByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(cabecera -> Objects.requireNonNull(cabecera.getFecha()).plusHours(-3));
    }

    @Override
    public List<String> findChequeraKeysByCbu(String cbu, Integer debitoTipoId) {
        return chequeraDebitoUseCaseProvider.getObject().findAllByCbu(cbu, debitoTipoId).stream()
                .map(debito -> debito.chequeraKey())
                .toList();
    }

    @Override
    public List<String> findChequeraKeysByVisa(String numeroTarjeta, Integer debitoTipoId) {
        return chequeraDebitoUseCaseProvider.getObject().findAllByVisa(numeroTarjeta, debitoTipoId).stream()
                .map(debito -> debito.chequeraKey())
                .toList();
    }

    @Override
    public List<TotalLectivo> findLectivoTotales(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return lectivoTotalUseCaseProvider.getObject().findAllByTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(total -> new TotalLectivo(total.getProductoId(), total.getTotal()))
                .toList();
    }

    @Override
    public void saveChequeraTotales(List<TotalChequeraInput> totals) {
        createChequeraTotalUseCaseProvider.getObject().createAllDatos(totals.stream()
                .map(total -> new CreateChequeraTotalUseCase.NuevaChequeraTotal(total.facultadId(),
                        total.tipoChequeraId(), total.chequeraSerieId(), total.productoId(), total.total(),
                        total.pagado()))
                .toList());
    }

    @Override
    public List<AlternativaLectivo> findLectivoAlternativas(Integer facultadId, Integer lectivoId,
                                                            Integer tipoChequeraId) {
        return getLectivoAlternativaUseCaseProvider.getObject()
                .getLectivoAlternativaByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(alternativa -> new AlternativaLectivo(alternativa.getProductoId(),
                        alternativa.getAlternativaId(), alternativa.getTitulo(), alternativa.getCuotas()))
                .toList();
    }

    @Override
    public void saveChequeraAlternativas(List<AlternativaChequeraInput> alternatives) {
        saveAllChequeraAlternativaUseCaseProvider.getObject().saveAllDatos(alternatives.stream()
                .map(alternativa -> new SaveAllChequeraAlternativaUseCase.NuevaChequeraAlternativa(
                        alternativa.facultadId(), alternativa.tipoChequeraId(), alternativa.chequeraSerieId(),
                        alternativa.productoId(), alternativa.alternativaId(), alternativa.titulo(),
                        alternativa.cuotas()))
                .toList());
    }

    @Override
    public List<CuotaLectivo> findLectivoCuotas(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                                Integer alternativaId) {
        return getLectivoCuotasByTipoUseCaseProvider.getObject()
                .getLectivoCuotasByTipo(facultadId, lectivoId, tipoChequeraId, alternativaId).stream()
                .map(cuota -> new CuotaLectivo(cuota.getProductoId(), cuota.getAlternativaId(), cuota.getCuotaId(),
                        cuota.getMes(), cuota.getAnho(), cuota.getVencimiento1(), cuota.getImporte1(),
                        cuota.getVencimiento2(), cuota.getImporte2(), cuota.getVencimiento3(), cuota.getImporte3()))
                .toList();
    }

    @Override
    public void saveChequeraCuotas(List<CuotaChequeraInput> cuotas) {
        saveAllChequeraCuotasUseCaseProvider.getObject().saveAllCalculandoCodigoBarras(cuotas.stream()
                .map(cuota -> new SaveAllChequeraCuotasUseCase.NuevaChequeraCuota(
                        cuota.chequeraId(), cuota.facultadId(), cuota.tipoChequeraId(), cuota.chequeraSerieId(),
                        cuota.productoId(), cuota.alternativaId(), cuota.cuotaId(), cuota.mes(), cuota.anho(),
                        cuota.arancelTipoId(), cuota.vencimiento1(), cuota.importe1(), cuota.importe1Original(),
                        cuota.vencimiento2(), cuota.importe2(), cuota.importe2Original(), cuota.vencimiento3(),
                        cuota.importe3(), cuota.importe3Original(), cuota.codigoBarras(), cuota.i2Of5(),
                        cuota.pagado(), cuota.baja(), cuota.manual(), cuota.compensada(), cuota.tramoId()))
                .toList());
    }
}
