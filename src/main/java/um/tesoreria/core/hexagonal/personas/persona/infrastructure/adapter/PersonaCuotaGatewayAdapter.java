package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllDebidasByProductoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllDebidasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindDebidasByFacultadAndLectivoAndGeograficaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraCuota;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaCuotaGateway;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaCuotaGatewayAdapter implements PersonaCuotaGateway {

    private final FindAllDebidasUseCase findAllDebidasUseCase;
    private final FindAllDebidasByProductoUseCase findAllDebidasByProductoUseCase;
    private final FindDebidasByFacultadAndLectivoAndGeograficaUseCase findDebidasByFacultadAndLectivoAndGeograficaUseCase;

    @Override
    public List<PersonaChequeraCuota> findAllDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId, OffsetDateTime referencia) {
        return findAllDebidasUseCase.findAllDebidas(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                referencia).stream().map(cuota -> PersonaChequeraCuota.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .importe1(cuota.getImporte1())
                .build()).toList();
    }

    @Override
    public List<PersonaChequeraCuota> findAllDebidasByProducto(Integer facultadId, Integer tipoChequeraId,
                                                               Long chequeraSerieId, Integer alternativaId,
                                                               Integer productoId, OffsetDateTime referencia) {
        return findAllDebidasByProductoUseCase.findAllDebidasByProducto(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId, productoId, referencia).stream().map(cuota -> PersonaChequeraCuota.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .importe1(cuota.getImporte1())
                .build()).toList();
    }

    @Override
    public List<PersonaChequeraCuota> findAllDebidasByFacultadAndLectivoAndGeografica(Integer facultadId,
                                                                                     Integer tipoChequeraId,
                                                                                     Integer lectivoId,
                                                                                     Integer geograficaId,
                                                                                     OffsetDateTime referencia) {
        return findDebidasByFacultadAndLectivoAndGeograficaUseCase
                .findAllDebidas(facultadId, tipoChequeraId, lectivoId, geograficaId, referencia).stream()
                .map(cuota -> PersonaChequeraCuota.builder()
                        .chequeraCuotaId(cuota.getChequeraCuotaId())
                        .chequeraId(cuota.getChequeraId())
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .importe1(cuota.getImporte1())
                        .build())
                .toList();
    }

}
