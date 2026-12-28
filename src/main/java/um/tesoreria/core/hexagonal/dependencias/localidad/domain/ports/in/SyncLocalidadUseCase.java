package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in;

public interface SyncLocalidadUseCase {

    void sync(Integer facultadId, Integer provinciaId, Integer localidadId);
}
