package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaDeudaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ChequeraCuotaDeudaQueryUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.CuotaDeudaRepository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.CuotaDeudaPayPerTicUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Adaptador de las vistas de deuda que usa la generación.
 */
@Component
@RequiredArgsConstructor
public class JpaCuotaDeudaRepositoryAdapter implements CuotaDeudaRepository {

    private final ChequeraCuotaDeudaQueryUseCase chequeraCuotaDeudaQueryUseCase;
    private final CuotaDeudaPayPerTicUseCase cuotaDeudaPayPerTicService;

    @Override
    public List<CuotaDeuda> findAllByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return chequeraCuotaDeudaQueryUseCase.findAllByRango(desde, hasta)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<CuotaDeuda> findAllByGrupoRango(Integer grupo, OffsetDateTime desde, OffsetDateTime hasta) {
        return chequeraCuotaDeudaQueryUseCase.findAllByGrupoRango(grupo, desde, hasta)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<CuotaDeuda> findAllMacroByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return chequeraCuotaDeudaQueryUseCase.findAllMacroByRango(desde, hasta)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<CuotaDeuda> findPptByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return cuotaDeudaPayPerTicService.findAllByVencimiento1Between(desde, hasta).stream()
                .map(cuota -> CuotaDeuda.builder()
                        .chequeraCuotaId(cuota.getChequeraCuotaId())
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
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
                        .codigoBarras(cuota.getCodigoBarras())
                        .pagado(cuota.getPagado())
                        .baja(cuota.getBaja())
                        .build())
                .toList();
    }

    private CuotaDeuda toDomain(ChequeraCuotaDeuda cuota) {
        var serie = cuota.getChequeraSerie();
        return CuotaDeuda.builder()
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
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .codigoBarras(cuota.getCodigoBarras())
                .pagado(cuota.getPagado())
                .baja(cuota.getBaja())
                .facultadNombre(serie == null || serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                .tipoChequeraNombre(serie == null || serie.getTipoChequera() == null ? null : serie.getTipoChequera().getNombre())
                .geograficaNombre(serie == null || serie.getGeografica() == null ? null : serie.getGeografica().getNombre())
                .personaNombre(nombrePersona(serie))
                .productoNombre(cuota.getProducto() == null ? null : cuota.getProducto().getNombre())
                .lectivoNombre(serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre())
                .personaId(serie == null ? null : serie.getPersonaId())
                .documentoId(serie == null ? null : serie.getDocumentoId())
                .personaCuit(serie == null || serie.getPersona() == null ? null : serie.getPersona().getCuit())
                .personaSexo(serie == null || serie.getPersona() == null ? null : serie.getPersona().getSexo())
                .build();
    }


    private String nombrePersona(ChequeraCuotaDeuda.Serie serie) {
        if (serie == null || serie.getPersona() == null) {
            return null;
        }
        return (Objects.toString(serie.getPersona().getApellido(), "") + ", "
                + Objects.toString(serie.getPersona().getNombre(), "")).trim();
    }

}
