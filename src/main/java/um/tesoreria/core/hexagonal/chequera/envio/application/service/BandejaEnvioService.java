package um.tesoreria.core.hexagonal.chequera.envio.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ConsultarBandejaEnvioUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioBandejaReader;

import java.util.List;

/**
 * Bandeja de control de envíos: normaliza y acota el filtro antes de delegar en el lector.
 *
 * <p>El lectivo es obligatorio para que la consulta siempre esté acotada; el tamaño de página se
 * limita a 100 filas porque el padrón de un lectivo puede superar las diez mil series.</p>
 */
@Service
@RequiredArgsConstructor
public class BandejaEnvioService implements ConsultarBandejaEnvioUseCase {

    private static final int TAMANIO_POR_DEFECTO = 25;
    private static final int TAMANIO_MAXIMO = 100;

    private final EnvioBandejaReader reader;

    @Override
    @Transactional(readOnly = true)
    public List<EnvioBandejaResumen> resumen(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        requireLectivo(lectivoId);
        return reader.resumen(lectivoId, facultadId, geograficaId);
    }

    @Override
    @Transactional(readOnly = true)
    public EnvioBandejaPagina items(EnvioBandejaFiltro filtro) {
        if (filtro == null) {
            throw new EnvioException("ENVIO_FILTRO_INVALIDO", "Faltan los filtros de la bandeja");
        }
        requireLectivo(filtro.getLectivoId());
        filtro.setPage(Math.max(0, filtro.getPage()));
        filtro.setSize(filtro.getSize() <= 0
                ? TAMANIO_POR_DEFECTO
                : Math.min(filtro.getSize(), TAMANIO_MAXIMO));
        return reader.items(filtro);
    }

    private static void requireLectivo(Integer lectivoId) {
        if (lectivoId == null || lectivoId <= 0) {
            throw new EnvioException("ENVIO_FILTRO_INVALIDO", "El lectivo es obligatorio");
        }
    }
}
