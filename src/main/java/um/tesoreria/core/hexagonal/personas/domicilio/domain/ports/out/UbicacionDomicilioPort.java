package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out;

public interface UbicacionDomicilioPort {

    void sincronizarProvinciaYLocalidad(Integer facultadId, Integer provinciaId, Integer localidadId);
}
