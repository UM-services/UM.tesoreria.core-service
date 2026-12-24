package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

public record EnvioAlcance(Integer lectivoId, Integer facultadId, Integer geograficaId) {

    public boolean completo() {
        return lectivoId != null && facultadId != null && geograficaId != null;
    }
}
