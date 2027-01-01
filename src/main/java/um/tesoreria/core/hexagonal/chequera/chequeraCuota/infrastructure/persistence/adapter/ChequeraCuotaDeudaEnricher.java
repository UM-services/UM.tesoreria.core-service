package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaDeudaEnricher {

    private final ObjectProvider<GetChequeraSerieByUniqueUseCase> getChequeraSerieByUniqueUseCaseProvider;
    private final ObjectProvider<GetProductoByIdUseCase> getProductoByIdUseCaseProvider;

    public List<ChequeraCuotaDeuda> enrich(List<ChequeraCuotaDeuda> filas) {
        if (filas == null || filas.isEmpty()) {
            return filas;
        }
        Map<Clave, Optional<ChequeraCuotaDeuda.Serie>> seriesCache = new HashMap<>();
        Map<Integer, Optional<ChequeraCuotaDeuda.Producto>> productosCache = new HashMap<>();
        for (ChequeraCuotaDeuda fila : filas) {
            if (fila == null) {
                continue;
            }
            if (fila.getFacultadId() != null && fila.getTipoChequeraId() != null && fila.getChequeraSerieId() != null) {
                Clave clave = new Clave(fila.getFacultadId(), fila.getTipoChequeraId(), fila.getChequeraSerieId());
                ChequeraCuotaDeuda.Serie serie = seriesCache.computeIfAbsent(clave, this::serie).orElse(null);
                if (serie != null) {
                    fila.setChequeraSerie(serie);
                }
            }
            if (fila.getProductoId() != null) {
                ChequeraCuotaDeuda.Producto producto = productosCache
                        .computeIfAbsent(fila.getProductoId(), this::producto).orElse(null);
                if (producto != null) {
                    fila.setProducto(producto);
                }
            }
        }
        return filas;
    }

    private Optional<ChequeraCuotaDeuda.Serie> serie(Clave clave) {
        return getChequeraSerieByUniqueUseCaseProvider.getObject()
                .getByUnique(clave.facultadId(), clave.tipoChequeraId(), clave.chequeraSerieId())
                .map(s -> {
                    var fac = s.getFacultad();
                    ChequeraCuotaDeuda.Facultad facultad = fac == null ? null : ChequeraCuotaDeuda.Facultad.builder()
                            .facultadId(fac.getFacultadId()).nombre(fac.getNombre()).build();
                    var tipo = s.getTipoChequera();
                    ChequeraCuotaDeuda.TipoChequera tipoChequera = tipo == null ? null
                            : ChequeraCuotaDeuda.TipoChequera.builder()
                            .tipoChequeraId(tipo.getTipoChequeraId()).nombre(tipo.getNombre()).build();
                    var geo = s.getGeografica();
                    ChequeraCuotaDeuda.Geografica geografica = geo == null ? null
                            : ChequeraCuotaDeuda.Geografica.builder()
                            .geograficaId(geo.getGeograficaId()).nombre(geo.getNombre()).build();
                    var lec = s.getLectivo();
                    ChequeraCuotaDeuda.Lectivo lectivo = lec == null ? null : ChequeraCuotaDeuda.Lectivo.builder()
                            .lectivoId(lec.getLectivoId()).nombre(lec.getNombre()).build();
                    var per = s.getPersona();
                    ChequeraCuotaDeuda.Persona persona = per == null ? null : ChequeraCuotaDeuda.Persona.builder()
                            .personaId(per.getPersonaId()).documentoId(per.getDocumentoId())
                            .apellido(per.getApellido()).nombre(per.getNombre())
                            .cuit(per.getCuit()).sexo(per.getSexo()).build();
                    return ChequeraCuotaDeuda.Serie.builder()
                            .chequeraId(s.getChequeraId())
                            .facultadId(s.getFacultadId())
                            .tipoChequeraId(s.getTipoChequeraId())
                            .chequeraSerieId(s.getChequeraSerieId())
                            .personaId(s.getPersonaId())
                            .documentoId(s.getDocumentoId())
                            .facultad(facultad)
                            .tipoChequera(tipoChequera)
                            .geografica(geografica)
                            .lectivo(lectivo)
                            .persona(persona)
                            .build();
                });
    }

    private Optional<ChequeraCuotaDeuda.Producto> producto(Integer productoId) {
        return getProductoByIdUseCaseProvider.getObject().getProductoById(productoId)
                .map(p -> ChequeraCuotaDeuda.Producto.builder()
                        .productoId(p.getProductoId()).nombre(p.getNombre()).build());
    }

    private record Clave(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
    }
}
