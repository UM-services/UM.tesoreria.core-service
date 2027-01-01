package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in;

public interface SyncCarreraUseCase {
    boolean exists(Integer facultadId, Integer planId, Integer carreraId);
    void create(Integer facultadId, Integer planId, Integer carreraId, String nombre, String iniciales,
                String titulo, Byte trabajoFinal, String resolucion, Byte chequeraUnica, Integer bloqueId,
                Integer obligatorias, Integer optativas, Byte vigente);
}
