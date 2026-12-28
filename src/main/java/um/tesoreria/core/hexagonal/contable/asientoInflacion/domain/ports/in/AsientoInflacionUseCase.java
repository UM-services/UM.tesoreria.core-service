package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in;

public interface AsientoInflacionUseCase {
    void generateAsientoInflacionResultado(Integer ejercicioId);
    void generateAsientoInflacionBienesUso(Integer ejercicioId);
}
