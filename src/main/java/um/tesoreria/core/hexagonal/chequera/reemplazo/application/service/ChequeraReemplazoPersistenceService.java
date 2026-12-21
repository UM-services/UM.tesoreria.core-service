package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in.ChequeraReemplazoPersistenceUseCase;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChequeraReemplazoPersistenceService implements ChequeraReemplazoPersistenceUseCase {

    private final ChequeraReemplazoRepository repository;

    @Override
    public Optional<ChequeraSerieReemplazo> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId) {
        return repository.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public Optional<ChequeraCuotaReemplazo> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId, Integer productoId,
                                                              Integer alternativaId, Integer cuotaId) {
        return repository.findCuotaByUnique(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    @Override
    public boolean existsPagoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                     Integer productoId, Integer alternativaId, Integer cuotaId) {
        return repository.existsPagoByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    @Override
    public int nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                         Integer alternativaId, Integer cuotaId) {
        return repository.findTopPagoByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                        cuotaId)
                .map(pago -> (pago.getOrden() == null ? 0 : pago.getOrden()) + 1)
                .orElse(0);
    }

    @Override
    public ChequeraPagoReemplazo savePago(Long clave, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                          Integer productoId, Integer alternativaId, Integer cuotaId, Integer orden,
                                          Integer mes, Integer anho, OffsetDateTime fecha,
                                          OffsetDateTime acreditacion, BigDecimal importe, String path, String archivo,
                                          String observaciones, Long archivoBancoId, Long archivoBancoIdAcreditacion,
                                          Integer verificador, Integer tipoPagoId) {
        return repository.savePago(ChequeraPagoReemplazo.builder()
                .chequeraPagoReemplazoId(clave)
                .facultadId(facultadId).tipoChequeraId(tipoChequeraId).chequeraSerieId(chequeraSerieId)
                .productoId(productoId).alternativaId(alternativaId).cuotaId(cuotaId)
                .orden(orden).mes(mes).anho(anho).fecha(fecha).acreditacion(acreditacion).importe(importe)
                .path(path).archivo(archivo).observaciones(observaciones).archivoBancoId(archivoBancoId)
                .archivoBancoIdAcreditacion(archivoBancoIdAcreditacion).verificador(verificador)
                .tipoPagoId(tipoPagoId).build());
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagosByArchivo(String archivo) {
        return repository.findPagosByArchivo(archivo);
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagosByCuota(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer productoId, Integer alternativaId,
                                                        Integer cuotaId) {
        return repository.findPagosByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    @Override
    public List<ChequeraCuotaReemplazo> findCuotasByPeriodo(Integer facultadId, Integer tipoChequeraId,
                                                            Long chequeraSerieId, Integer productoId, Integer cuotaId,
                                                            int mes, int anho) {
        return repository.findCuotasByPeriodo(facultadId, tipoChequeraId, chequeraSerieId, productoId, cuotaId, mes,
                anho);
    }

    @Override
    public void deletePagosByArchivo(String archivo) {
        repository.deletePagosByArchivo(archivo);
    }

    @Override
    public void updateCuotaPagado(Long clave, Byte pagado) {
        repository.updateCuotaPagado(clave, pagado == null ? (byte) 0 : pagado);
    }

    @Override
    public void recalculateTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                 Integer productoId, Integer alternativaId) {
        repository.recalculateTotal(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId);
    }
}
