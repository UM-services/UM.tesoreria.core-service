package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.correlativo.domain.ports.in.ReservarCorrelativoAnualUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.out.CompraFormalizacionSecuenciaPort;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.infrastructure.persistence.entity.CompraFormalizacionSecuenciaEntity;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.infrastructure.persistence.repository.JpaCompraFormalizacionSecuenciaRepository;

import java.util.Optional;

/** Reserva del correlativo anual de órdenes de compra con lock pesimista. */
@Component
@RequiredArgsConstructor
public class CompraFormalizacionSecuenciaRepositoryAdapter implements CompraFormalizacionSecuenciaPort {

    private final JpaCompraFormalizacionSecuenciaRepository repository;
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
                repository.saveAndFlush(CompraFormalizacionSecuenciaEntity.builder()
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
