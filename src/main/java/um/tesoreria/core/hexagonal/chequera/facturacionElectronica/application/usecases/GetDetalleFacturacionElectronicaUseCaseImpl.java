package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DetalleFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.GetDetalleFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class GetDetalleFacturacionElectronicaUseCaseImpl implements GetDetalleFacturacionElectronicaUseCase {

    private final SedeAccessPort sedeAccessPort;
    private final FacturacionElectronicaDataPort dataPort;
    private final DelegacionFacturacionElectronicaRepository delegacionRepository;

    @Override
    public DetalleFacturacionElectronica get(Long userId, Integer facultadId, Integer tipoChequeraId,
                                              Long chequeraSerieId) {
        sedeAccessPort.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
        DatosChequera chequera = dataPort.findChequera(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new FacturacionElectronicaChequeraNotFoundException(
                        "No se encontró la chequera " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));

        DelegacionFacturacionElectronica delegacion = delegacionRepository
                .findByChequeraId(chequera.getChequeraId())
                .orElse(null);
        List<PagoFacturacionElectronica> pagos = dataPort.findPagos(facultadId, tipoChequeraId, chequeraSerieId);
        List<PagoFacturacionElectronica> pagosSeguros = pagos == null ? List.of() : pagos;
        List<Long> pagoIds = pagosSeguros.stream()
                .map(PagoFacturacionElectronica::getChequeraPagoId)
                .filter(Objects::nonNull)
                .toList();
        List<ReciboFacturacionElectronica> recibos = pagoIds.isEmpty()
                ? List.of()
                : dataPort.findRecibosByPagoIds(pagoIds);

        return DetalleFacturacionElectronica.builder()
                .delegacion(delegacion)
                .recibos(recibos == null ? List.of() : recibos)
                .pagos(pagosSeguros)
                .build();
    }
}
