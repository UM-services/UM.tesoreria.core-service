package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraPagoPlanillaEnricher {

    private final ObjectProvider<GetFacultadByIdUseCase> getFacultadByIdUseCaseProvider;
    private final ObjectProvider<GetTipoChequeraByIdUseCase> getTipoChequeraByIdUseCaseProvider;
    private final ObjectProvider<GetLectivoByIdUseCase> getLectivoByIdUseCaseProvider;
    private final ObjectProvider<GetGeograficaByIdUseCase> getGeograficaByIdUseCaseProvider;
    private final ObjectProvider<GetPersonaByUniqueUseCase> getPersonaByUniqueUseCaseProvider;
    private final ObjectProvider<GetDomicilioByUniqueUseCase> getDomicilioByUniqueUseCaseProvider;
    private final ObjectProvider<GetChequeraSerieByUniqueUseCase> getChequeraSerieByUniqueUseCaseProvider;

    public List<ChequeraPagoPlanilla> enrich(List<ChequeraPagoPlanilla> filas) {
        GetFacultadByIdUseCase facultades = getFacultadByIdUseCaseProvider.getObject();
        GetTipoChequeraByIdUseCase tipos = getTipoChequeraByIdUseCaseProvider.getObject();
        GetLectivoByIdUseCase lectivos = getLectivoByIdUseCaseProvider.getObject();
        GetGeograficaByIdUseCase geograficas = getGeograficaByIdUseCaseProvider.getObject();
        GetPersonaByUniqueUseCase personas = getPersonaByUniqueUseCaseProvider.getObject();
        GetDomicilioByUniqueUseCase domicilios = getDomicilioByUniqueUseCaseProvider.getObject();
        GetChequeraSerieByUniqueUseCase series = getChequeraSerieByUniqueUseCaseProvider.getObject();
        Map<Integer, String> facultadCache = new HashMap<>();
        Map<Integer, String> tipoCache = new HashMap<>();
        Map<Integer, String> lectivoCache = new HashMap<>();
        Map<Integer, String> geograficaCache = new HashMap<>();
        Map<String, String[]> personaCache = new HashMap<>();
        Map<String, String[]> domicilioCache = new HashMap<>();
        Map<String, Optional<DatosSerie>> serieCache = new HashMap<>();

        for (ChequeraPagoPlanilla fila : filas) {
            if (fila.getFacultadId() != null && fila.getTipoChequeraId() != null && fila.getChequeraSerieId() != null) {
                String key = fila.getFacultadId() + "-" + fila.getTipoChequeraId() + "-" + fila.getChequeraSerieId();
                DatosSerie datos = serieCache.computeIfAbsent(key,
                        k -> series.getByUnique(fila.getFacultadId(), fila.getTipoChequeraId(), fila.getChequeraSerieId())
                                .map(s -> new DatosSerie(s.getLectivoId(), s.getGeograficaId(), s.getPersonaId(),
                                        s.getDocumentoId()))).orElse(null);
                if (datos != null) {
                    if (fila.getLectivoId() == null) fila.setLectivoId(datos.lectivoId());
                    if (fila.getGeograficaId() == null) fila.setGeograficaId(datos.geograficaId());
                    if (fila.getPersonaId() == null) fila.setPersonaId(datos.personaId());
                    if (fila.getDocumentoId() == null) fila.setDocumentoId(datos.documentoId());
                }
            }
            if (fila.getFacultadId() != null) {
                fila.setFacultadNombre(facultadCache.computeIfAbsent(fila.getFacultadId(),
                        id -> facultades.getById(id).map(f -> f.getNombre()).orElse(fila.getFacultadNombre() == null ? "" : fila.getFacultadNombre())));
            }
            if (fila.getTipoChequeraId() != null) {
                fila.setTipoChequeraNombre(tipoCache.computeIfAbsent(fila.getTipoChequeraId(),
                        id -> tipos.getTipoChequeraById(id).map(t -> t.getNombre()).orElse(fila.getTipoChequeraNombre() == null ? "" : fila.getTipoChequeraNombre())));
            }
            if (fila.getLectivoId() != null) {
                fila.setLectivoNombre(lectivoCache.computeIfAbsent(fila.getLectivoId(),
                        id -> lectivos.getLectivoById(id).map(l -> l.getNombre()).orElse(fila.getLectivoNombre() == null ? "" : fila.getLectivoNombre())));
            }
            if (fila.getGeograficaId() != null) {
                fila.setGeograficaNombre(geograficaCache.computeIfAbsent(fila.getGeograficaId(),
                        id -> geograficas.getGeograficaById(id).map(g -> g.getNombre()).orElse(fila.getGeograficaNombre() == null ? "" : fila.getGeograficaNombre())));
            }
            if (fila.getPersonaId() != null && fila.getDocumentoId() != null) {
                String key = fila.getPersonaId() + "." + fila.getDocumentoId();
                String[] persona = personaCache.computeIfAbsent(key, k -> personas.findOptionalByUnique(fila.getPersonaId(), fila.getDocumentoId())
                        .map(p -> new String[]{p.getApellido(), p.getNombre()})
                        .orElse(new String[]{fila.getApellido() == null ? "" : fila.getApellido(),
                                fila.getNombre() == null ? "" : fila.getNombre()}));
                fila.setApellido(persona[0] == null ? "" : persona[0]);
                fila.setNombre(persona[1] == null ? "" : persona[1]);
                String[] domicilio = domicilioCache.computeIfAbsent(key, k -> domicilios.findOptionalByUnique(fila.getPersonaId(), fila.getDocumentoId())
                        .map(d -> new String[]{d.getEmailInstitucional(), d.getEmailPersonal()})
                        .orElse(new String[]{fila.getEmailInstitucional() == null ? "" : fila.getEmailInstitucional(),
                                fila.getEmailPersonal() == null ? "" : fila.getEmailPersonal()}));
                fila.setEmailInstitucional(domicilio[0] == null ? "" : domicilio[0]);
                fila.setEmailPersonal(domicilio[1] == null ? "" : domicilio[1]);
            }
        }
        return filas;
    }

    private record DatosSerie(Integer lectivoId, Integer geograficaId, BigDecimal personaId, Integer documentoId) {
    }
}
