package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ChequeraCuotaDeudaQueryUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.CuotaDeudaRepository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.CuotaDeudaPayPerTicUseCase;

import java.math.BigDecimal;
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
                .stream().map(cuota -> {
                    var serie = cuota.getChequeraSerie();
                    var persona = serie == null ? null : serie.getPersona();
                    return cuota(cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                            cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                            cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                            cuota.getVencimiento1(), cuota.getImporte1(), cuota.getVencimiento2(),
                            cuota.getImporte2(), cuota.getVencimiento3(), cuota.getImporte3(),
                            cuota.getCodigoBarras(), cuota.getPagado(), cuota.getBaja(),
                            serie == null || serie.getFacultad() == null ? null : serie.getFacultad().getNombre(),
                            serie == null || serie.getTipoChequera() == null ? null
                                    : serie.getTipoChequera().getNombre(),
                            serie == null || serie.getGeografica() == null ? null
                                    : serie.getGeografica().getNombre(),
                            persona == null ? null
                                    : nombrePersona(persona.getApellido(), persona.getNombre()),
                            cuota.getProducto() == null ? null : cuota.getProducto().getNombre(),
                            serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre(),
                            serie == null ? null : serie.getPersonaId(),
                            serie == null ? null : serie.getDocumentoId(),
                            persona == null ? null : persona.getCuit(),
                            persona == null ? null : persona.getSexo());
                }).toList();
    }

    @Override
    public List<CuotaDeuda> findAllByGrupoRango(Integer grupo, OffsetDateTime desde, OffsetDateTime hasta) {
        return chequeraCuotaDeudaQueryUseCase.findAllByGrupoRango(grupo, desde, hasta)
                .stream().map(cuota -> {
                    var serie = cuota.getChequeraSerie();
                    var persona = serie == null ? null : serie.getPersona();
                    return cuota(cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                            cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                            cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                            cuota.getVencimiento1(), cuota.getImporte1(), cuota.getVencimiento2(),
                            cuota.getImporte2(), cuota.getVencimiento3(), cuota.getImporte3(),
                            cuota.getCodigoBarras(), cuota.getPagado(), cuota.getBaja(),
                            serie == null || serie.getFacultad() == null ? null : serie.getFacultad().getNombre(),
                            serie == null || serie.getTipoChequera() == null ? null
                                    : serie.getTipoChequera().getNombre(),
                            serie == null || serie.getGeografica() == null ? null
                                    : serie.getGeografica().getNombre(),
                            persona == null ? null
                                    : nombrePersona(persona.getApellido(), persona.getNombre()),
                            cuota.getProducto() == null ? null : cuota.getProducto().getNombre(),
                            serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre(),
                            serie == null ? null : serie.getPersonaId(),
                            serie == null ? null : serie.getDocumentoId(),
                            persona == null ? null : persona.getCuit(),
                            persona == null ? null : persona.getSexo());
                }).toList();
    }

    @Override
    public List<CuotaDeuda> findAllMacroByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return chequeraCuotaDeudaQueryUseCase.findAllMacroByRango(desde, hasta)
                .stream().map(cuota -> {
                    var serie = cuota.getChequeraSerie();
                    var persona = serie == null ? null : serie.getPersona();
                    return cuota(cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                            cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                            cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                            cuota.getVencimiento1(), cuota.getImporte1(), cuota.getVencimiento2(),
                            cuota.getImporte2(), cuota.getVencimiento3(), cuota.getImporte3(),
                            cuota.getCodigoBarras(), cuota.getPagado(), cuota.getBaja(),
                            serie == null || serie.getFacultad() == null ? null : serie.getFacultad().getNombre(),
                            serie == null || serie.getTipoChequera() == null ? null
                                    : serie.getTipoChequera().getNombre(),
                            serie == null || serie.getGeografica() == null ? null
                                    : serie.getGeografica().getNombre(),
                            persona == null ? null
                                    : nombrePersona(persona.getApellido(), persona.getNombre()),
                            cuota.getProducto() == null ? null : cuota.getProducto().getNombre(),
                            serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre(),
                            serie == null ? null : serie.getPersonaId(),
                            serie == null ? null : serie.getDocumentoId(),
                            persona == null ? null : persona.getCuit(),
                            persona == null ? null : persona.getSexo());
                }).toList();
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

    private CuotaDeuda cuota(Long chequeraCuotaId, Long chequeraId, Integer facultadId, Integer tipoChequeraId,
                             Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId,
                             Integer mes, Integer anho, OffsetDateTime vencimiento1, BigDecimal importe1,
                             OffsetDateTime vencimiento2, BigDecimal importe2, OffsetDateTime vencimiento3,
                             BigDecimal importe3, String codigoBarras, Byte pagado, Byte baja,
                             String facultadNombre, String tipoChequeraNombre, String geograficaNombre,
                             String personaNombre, String productoNombre, String lectivoNombre,
                             BigDecimal personaId, Integer documentoId, String personaCuit, String personaSexo) {
        return CuotaDeuda.builder()
                .chequeraCuotaId(chequeraCuotaId)
                .chequeraId(chequeraId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .mes(mes)
                .anho(anho)
                .vencimiento1(vencimiento1)
                .importe1(importe1)
                .vencimiento2(vencimiento2)
                .importe2(importe2)
                .vencimiento3(vencimiento3)
                .importe3(importe3)
                .codigoBarras(codigoBarras)
                .pagado(pagado)
                .baja(baja)
                .facultadNombre(facultadNombre)
                .tipoChequeraNombre(tipoChequeraNombre)
                .geograficaNombre(geograficaNombre)
                .personaNombre(personaNombre)
                .productoNombre(productoNombre)
                .lectivoNombre(lectivoNombre)
                .personaId(personaId)
                .documentoId(documentoId)
                .personaCuit(personaCuit)
                .personaSexo(personaSexo)
                .build();
    }

    private static String nombrePersona(String apellido, String nombre) {
        return (Objects.toString(apellido, "") + ", " + Objects.toString(nombre, "")).trim();
    }

}
