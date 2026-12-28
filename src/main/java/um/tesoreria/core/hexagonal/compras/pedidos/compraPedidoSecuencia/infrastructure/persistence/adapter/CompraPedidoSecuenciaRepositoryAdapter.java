package um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.correlativo.domain.ports.in.ReservarCorrelativoAnualUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.domain.ports.out.CompraPedidoSecuenciaRepository;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.infrastructure.persistence.entity.CompraPedidoSecuenciaEntity;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.infrastructure.persistence.repository.JpaCompraPedidoSecuenciaRepository;

import java.util.Optional;

/** Reserva del correlativo anual del pedido con lock pesimista. */
@Component
@RequiredArgsConstructor
public class CompraPedidoSecuenciaRepositoryAdapter implements CompraPedidoSecuenciaRepository {

    private final JpaCompraPedidoSecuenciaRepository jpaCompraPedidoSecuenciaRepository;
    private final ReservarCorrelativoAnualUseCase reserva;

    @Override
    public int reservarSiguienteNumero(Integer ejercicioId, Integer anio) {
        return reserva.reservar(ejercicioId, anio, new ReservarCorrelativoAnualUseCase.Operaciones() {
            @Override
            public boolean exists(Integer id) {
                return jpaCompraPedidoSecuenciaRepository.existsById(id);
            }

            @Override
            public void crear(Integer id, Integer anioCreacion) {
                jpaCompraPedidoSecuenciaRepository.saveAndFlush(CompraPedidoSecuenciaEntity.builder()
                        .ejercicioId(id)
                        .anio(anioCreacion)
                        .ultimoNumero(0)
                        .build());
            }

            @Override
            public Optional<Integer> incrementarConLock(Integer id) {
                return jpaCompraPedidoSecuenciaRepository.findWithLockByEjercicioId(id).map(secuencia -> {
                    int siguiente = secuencia.getUltimoNumero() == null ? 1 : secuencia.getUltimoNumero() + 1;
                    secuencia.setUltimoNumero(siguiente);
                    return siguiente;
                });
            }
        });
    }

}
