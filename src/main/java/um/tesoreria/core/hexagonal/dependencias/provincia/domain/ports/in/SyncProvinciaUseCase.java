package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in;

public interface SyncProvinciaUseCase {

    void sync(Integer facultadId, Integer provinciaId);
}
