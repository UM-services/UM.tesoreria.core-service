package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

@Component
public class ChequeraCuotaDeudaMapper {

    public ChequeraCuotaDeuda toDomain(ChequeraCuotaEntity entity) {
        if (entity == null) return null;
        ChequeraCuotaDeuda.ChequeraCuotaDeudaBuilder builder = ChequeraCuotaDeuda.builder()
                .chequeraCuotaId(entity.getChequeraCuotaId())
                .chequeraId(entity.getChequeraId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .cuotaId(entity.getCuotaId())
                .mes(entity.getMes() == null ? 0 : entity.getMes())
                .anho(entity.getAnho() == null ? 0 : entity.getAnho())
                .arancelTipoId(entity.getArancelTipoId() == null ? null : entity.getArancelTipoId().longValue())
                .vencimiento1(entity.getVencimiento1())
                .importe1(entity.getImporte1())
                .importe1Original(entity.getImporte1Original())
                .vencimiento2(entity.getVencimiento2())
                .importe2(entity.getImporte2())
                .importe2Original(entity.getImporte2Original())
                .vencimiento3(entity.getVencimiento3())
                .importe3(entity.getImporte3())
                .importe3Original(entity.getImporte3Original())
                .codigoBarras(entity.getCodigoBarras())
                .i2Of5(entity.getI2Of5())
                .pagado(entity.getPagado() == null ? (byte) 0 : entity.getPagado())
                .baja(entity.getBaja() == null ? (byte) 0 : entity.getBaja())
                .manual(entity.getManual() == null ? (byte) 0 : entity.getManual())
                .tramoId(entity.getTramoId() == null ? 0 : entity.getTramoId());

        var serieEntity = entity.getChequeraSerie();
        if (serieEntity != null) {
            ChequeraCuotaDeuda.Serie.SerieBuilder serieBuilder = ChequeraCuotaDeuda.Serie.builder()
                    .chequeraId(serieEntity.getChequeraId())
                    .facultadId(serieEntity.getFacultadId())
                    .tipoChequeraId(serieEntity.getTipoChequeraId())
                    .chequeraSerieId(serieEntity.getChequeraSerieId())
                    .personaId(serieEntity.getPersonaId())
                    .documentoId(serieEntity.getDocumentoId());
            var facultad = serieEntity.getFacultad();
            if (facultad != null) {
                serieBuilder.facultad(ChequeraCuotaDeuda.Facultad.builder()
                        .facultadId(facultad.getFacultadId()).nombre(facultad.getNombre()).build());
            }
            var tipoChequera = serieEntity.getTipoChequera();
            if (tipoChequera != null) {
                serieBuilder.tipoChequera(ChequeraCuotaDeuda.TipoChequera.builder()
                        .tipoChequeraId(tipoChequera.getTipoChequeraId()).nombre(tipoChequera.getNombre()).build());
            }
            var geografica = serieEntity.getGeografica();
            if (geografica != null) {
                serieBuilder.geografica(ChequeraCuotaDeuda.Geografica.builder()
                        .geograficaId(geografica.getGeograficaId()).nombre(geografica.getNombre()).build());
            }
            var lectivo = serieEntity.getLectivo();
            if (lectivo != null) {
                serieBuilder.lectivo(ChequeraCuotaDeuda.Lectivo.builder()
                        .lectivoId(lectivo.getLectivoId()).nombre(lectivo.getNombre()).build());
            }
            var persona = serieEntity.getPersona();
            if (persona != null) {
                serieBuilder.persona(ChequeraCuotaDeuda.Persona.builder()
                        .personaId(persona.getPersonaId())
                        .documentoId(persona.getDocumentoId())
                        .apellido(persona.getApellido())
                        .nombre(persona.getNombre())
                        .cuit(persona.getCuit())
                        .sexo(persona.getSexo())
                        .build());
            }
            builder.chequeraSerie(serieBuilder.build());
        }

        var producto = entity.getProducto();
        if (producto != null) {
            builder.producto(ChequeraCuotaDeuda.Producto.builder()
                    .productoId(producto.getProductoId())
                    .nombre(producto.getNombre())
                    .build());
        }
        return builder.build();
    }

}
