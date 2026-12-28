package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.correlativo.domain.ports.in.ReservarCorrelativoAnualUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.ports.out.CompraRecepcionSecuenciaPort;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.persistence.entity.CompraRecepcionSecuenciaEntity;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.persistence.repository.JpaCompraRecepcionSecuenciaRepository;

import java.util.Optional;

/** Reserva del correlativo anual de recepciones con lock pesimista. */
@Component
@RequiredArgsConstructor
public class CompraRecepcionSecuenciaRepositoryAdapter implements CompraRecepcionSecuenciaPort {

    private final JpaCompraRecepcionSecuenciaRepository repository;
    private final ReservarCorrelativoAnualUseCase reserva;

    @Override
    public int reservarNumero(Integer ejercicioId, Integer anio) {
        return reserva.reservar(ejercicioId, anio, new ReservarCorrelativoAnualUseCase.Operaciones() {
            @Override
            public boolean exists(Integer id) {
                return repository.existsById(id);
            }

            @Override
            public void crear(Integer id, Integer anioCreacion) {
                repository.saveAndFlush(CompraRecepcionSecuenciaEntity.builder()
                        .ejercicioId(id)
                        .anio(anioCreacion)
                        .ultimoNumero(0)
                        .build());
            }

            @Override
            public Optional<Integer> incrementarConLock(Integer id) {
                return repository.findWithLockByEjercicioId(id).map(secuencia -> {
                    int siguiente = secuencia.getUltimoNumero() == null ? 1 : secuencia.getUltimoNumero() + 1;
                    secuencia.setUltimoNumero(siguiente);
                    return siguiente;
                });
            }
        });
    }

}
