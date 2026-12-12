package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

public record ArancelInputMateria(String materiaId, String nombre, Integer anioPlan, PeriodoArancel periodo) {
}
