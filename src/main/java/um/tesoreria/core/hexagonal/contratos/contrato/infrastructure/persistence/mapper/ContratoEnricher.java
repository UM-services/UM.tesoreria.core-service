package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFacultadResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoGeograficaResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaResumen;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Completa los resúmenes de facultad, geográfica y persona de los contratos leyendo los puertos
 * públicos de sus slices dueños. Evita N+1 dentro de un mismo lote cacheando por clave.
 */
@Component
@RequiredArgsConstructor
public class ContratoEnricher {

    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;

    public Contrato enrich(Contrato contrato) {
        if (contrato == null) {
            return null;
        }
        return enrich(List.of(contrato)).get(0);
    }

    public List<Contrato> enrich(List<Contrato> contratos) {
        if (contratos == null || contratos.isEmpty()) {
            return contratos == null ? List.of() : contratos;
        }
        Map<Integer, String> facultades = new HashMap<>();
        Map<Integer, String> geograficas = new HashMap<>();
        Map<PersonaClave, ContratoPersonaResumen> personas = new HashMap<>();
        List<Contrato> resultado = new ArrayList<>(contratos.size());
        for (Contrato contrato : contratos) {
            if (contrato == null) {
                resultado.add(null);
                continue;
            }
            enrichFacultad(contrato, facultades);
            enrichGeografica(contrato, geograficas);
            enrichPersona(contrato, personas);
            resultado.add(contrato);
        }
        return resultado;
    }

    private void enrichFacultad(Contrato contrato, Map<Integer, String> cache) {
        Integer id = contrato.getFacultadId();
        if (id == null) {
            contrato.setFacultad(null);
            return;
        }
        if (!cache.containsKey(id)) {
            cache.put(id, getFacultadByIdUseCase.getById(id)
                    .map(facultad -> facultad.getNombre())
                    .orElse(null));
        }
        String nombre = cache.get(id);
        contrato.setFacultad(nombre == null ? null : new ContratoFacultadResumen(nombre));
    }

    private void enrichGeografica(Contrato contrato, Map<Integer, String> cache) {
        Integer id = contrato.getGeograficaId();
        if (id == null) {
            contrato.setGeografica(null);
            return;
        }
        if (!cache.containsKey(id)) {
            cache.put(id, getGeograficaByIdUseCase.getGeograficaById(id)
                    .map(geografica -> geografica.getNombre())
                    .orElse(null));
        }
        String nombre = cache.get(id);
        contrato.setGeografica(nombre == null ? null : new ContratoGeograficaResumen(nombre));
    }

    private void enrichPersona(Contrato contrato, Map<PersonaClave, ContratoPersonaResumen> cache) {
        if (contrato.getPersonaId() == null || contrato.getDocumentoId() == null) {
            contrato.setPersona(null);
            return;
        }
        PersonaClave clave = new PersonaClave(contrato.getPersonaId(), contrato.getDocumentoId());
        if (!cache.containsKey(clave)) {
            cache.put(clave, getPersonaByUniqueUseCase
                    .findOptionalByUnique(contrato.getPersonaId(), contrato.getDocumentoId())
                    .map(persona -> new ContratoPersonaResumen(persona.getPersonaId(), persona.getApellido(),
                            persona.getNombre(), persona.getCuit()))
                    .orElse(null));
        }
        contrato.setPersona(cache.get(clave));
    }

    private record PersonaClave(BigDecimal personaId, Integer documentoId) {
    }
}
