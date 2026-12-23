package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in;

public interface GetFacultadUrlUseCase {
    String getBaseUrl(Integer facultadId);
}
