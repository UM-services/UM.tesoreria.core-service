package um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ChequeraCuotaDeudaQueryUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaDeudaConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaDeudaConsultaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCuotaDeudaConsultaRepositoryAdapter implements CuotaDeudaConsultaRepository {

    private final ChequeraCuotaDeudaQueryUseCase queryUseCase;

    @Override
    public List<CuotaDeudaConsulta> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe) {
        return queryUseCase
                .findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                        geograficaId, mes, anho, baja, pagado, importe)
                .stream().map(cuota -> {
                    var serie = cuota.getChequeraSerie();
                    var facultad = serie == null ? null : serie.getFacultad();
                    var tipo = serie == null ? null : serie.getTipoChequera();
                    var lectivo = serie == null ? null : serie.getLectivo();
                    var sede = serie == null ? null : serie.getGeografica();
                    var persona = serie == null ? null : serie.getPersona();
                    return CuotaDeudaConsulta.builder()
                            .facultadId(cuota.getFacultadId())
                            .facultadNombre(facultad == null ? null : facultad.getNombre())
                            .tipoChequeraId(cuota.getTipoChequeraId())
                            .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                            .chequeraSerieId(cuota.getChequeraSerieId())
                            .personaId(serie == null ? null : serie.getPersonaId())
                            .documentoId(serie == null ? null : serie.getDocumentoId())
                            .apellido(persona == null ? null : persona.getApellido())
                            .nombre(persona == null ? null : persona.getNombre())
                            .lectivoNombre(lectivo == null ? null : lectivo.getNombre())
                            .geograficaNombre(sede == null ? null : sede.getNombre())
                            .mes(cuota.getMes())
                            .anho(cuota.getAnho())
                            .vencimiento1(cuota.getVencimiento1())
                            .importe1(cuota.getImporte1())
                            .build();
                }).toList();
    }

    @Override
    public List<CuotaDeudaConsulta> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe) {
        return queryUseCase
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, mes, anho, baja, pagado, vencimiento, importe)
                .stream().map(cuota -> {
                    var serie = cuota.getChequeraSerie();
                    var facultad = serie == null ? null : serie.getFacultad();
                    var tipo = serie == null ? null : serie.getTipoChequera();
                    var lectivo = serie == null ? null : serie.getLectivo();
                    var sede = serie == null ? null : serie.getGeografica();
                    var persona = serie == null ? null : serie.getPersona();
                    return CuotaDeudaConsulta.builder()
                            .facultadId(cuota.getFacultadId())
                            .facultadNombre(facultad == null ? null : facultad.getNombre())
                            .tipoChequeraId(cuota.getTipoChequeraId())
                            .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                            .chequeraSerieId(cuota.getChequeraSerieId())
                            .personaId(serie == null ? null : serie.getPersonaId())
                            .documentoId(serie == null ? null : serie.getDocumentoId())
                            .apellido(persona == null ? null : persona.getApellido())
                            .nombre(persona == null ? null : persona.getNombre())
                            .lectivoNombre(lectivo == null ? null : lectivo.getNombre())
                            .geograficaNombre(sede == null ? null : sede.getNombre())
                            .mes(cuota.getMes())
                            .anho(cuota.getAnho())
                            .vencimiento1(cuota.getVencimiento1())
                            .importe1(cuota.getImporte1())
                            .build();
                }).toList();
    }

    @Override
    public List<CuotaDeudaConsulta> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe) {
        return queryUseCase
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, baja, pagado, vencimiento, importe)
                .stream().map(cuota -> {
                    var serie = cuota.getChequeraSerie();
                    var facultad = serie == null ? null : serie.getFacultad();
                    var tipo = serie == null ? null : serie.getTipoChequera();
                    var lectivo = serie == null ? null : serie.getLectivo();
                    var sede = serie == null ? null : serie.getGeografica();
                    var persona = serie == null ? null : serie.getPersona();
                    return CuotaDeudaConsulta.builder()
                            .facultadId(cuota.getFacultadId())
                            .facultadNombre(facultad == null ? null : facultad.getNombre())
                            .tipoChequeraId(cuota.getTipoChequeraId())
                            .tipoChequeraNombre(tipo == null ? null : tipo.getNombre())
                            .chequeraSerieId(cuota.getChequeraSerieId())
                            .personaId(serie == null ? null : serie.getPersonaId())
                            .documentoId(serie == null ? null : serie.getDocumentoId())
                            .apellido(persona == null ? null : persona.getApellido())
                            .nombre(persona == null ? null : persona.getNombre())
                            .lectivoNombre(lectivo == null ? null : lectivo.getNombre())
                            .geograficaNombre(sede == null ? null : sede.getNombre())
                            .mes(cuota.getMes())
                            .anho(cuota.getAnho())
                            .vencimiento1(cuota.getVencimiento1())
                            .importe1(cuota.getImporte1())
                            .build();
                }).toList();
    }

}
