package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetClaseChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.ClaseChequeraResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraCatalogoGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioChequeraClaseChequeraCatalogoGatewayAdapter implements UsuarioChequeraClaseChequeraCatalogoGateway {

    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    private final GetClaseChequeraByIdUseCase getClaseChequeraByIdUseCase;
    private final GetAllClaseChequeraUseCase getAllClaseChequeraUseCase;

    @Override
    public boolean existsUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId).isPresent();
    }

    @Override
    public Optional<ClaseChequeraResumen> findClaseChequera(Integer claseChequeraId) {
        return getClaseChequeraByIdUseCase.getClaseChequeraById(claseChequeraId)
                .map(clase -> ClaseChequeraResumen.builder()
                        .claseChequeraId(clase.getClaseChequeraId())
                        .nombre(clase.getNombre())
                        .preuniversitario(clase.getPreuniversitario())
                        .grado(clase.getGrado())
                        .posgrado(clase.getPosgrado())
                        .curso(clase.getCurso())
                        .secundario(clase.getSecundario())
                        .titulo(clase.getTitulo())
                        .tramite(clase.getTramite())
                        .build());
    }

    @Override
    public List<ClaseChequeraResumen> findAllClasesChequera() {
        return getAllClaseChequeraUseCase.getAllClaseChequera().stream()
                .map(clase -> ClaseChequeraResumen.builder()
                        .claseChequeraId(clase.getClaseChequeraId())
                        .nombre(clase.getNombre())
                        .preuniversitario(clase.getPreuniversitario())
                        .grado(clase.getGrado())
                        .posgrado(clase.getPosgrado())
                        .curso(clase.getCurso())
                        .secundario(clase.getSecundario())
                        .titulo(clase.getTitulo())
                        .tramite(clase.getTramite())
                        .build())
                .toList();
    }
}
