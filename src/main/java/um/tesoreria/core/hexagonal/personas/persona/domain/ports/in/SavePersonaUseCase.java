package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;

import java.math.BigDecimal;

public interface SavePersonaUseCase {
    Persona create(Persona persona);
    Persona update(Persona persona, Long uniqueId);

    default Persona create(PersonaSaveRequest request) {
        return create(Persona.builder()
                .uniqueId(request.uniqueId())
                .personaId(request.personaId())
                .documentoId(request.documentoId())
                .apellido(request.apellido())
                .nombre(request.nombre())
                .sexo(request.sexo())
                .primero(request.primero())
                .cuit(request.cuit())
                .cbu(request.cbu())
                .password(request.password())
                .hpum(request.hpum())
                .numeroPrefijo(request.numeroPrefijo())
                .numeroPosfijo(request.numeroPosfijo())
                .guaraniPersona(request.guaraniPersona())
                .build());
    }

    record PersonaSaveRequest(Long uniqueId, BigDecimal personaId, Integer documentoId, String apellido,
                              String nombre, String sexo, Byte primero, String cuit, String cbu, String password,
                              Byte hpum, String numeroPrefijo, String numeroPosfijo, Long guaraniPersona) {
    }
}
