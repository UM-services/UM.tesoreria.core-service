package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivo;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoOverride;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoPermiso;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoUsuario;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.out.PermisoEfectivoGateway;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Component
@RequiredArgsConstructor
public class GetPermisosEfectivosUseCaseImpl implements GetPermisosEfectivosUseCase {

    private final PermisoEfectivoGateway permisoEfectivoGateway;

    @Override
    public PermisoEfectivo getPermisosEfectivos(Long userId) {
        if (userId == null) {
            throw new PermisoEfectivoException("userId es requerido");
        }
        PermisoEfectivoUsuario usuario = permisoEfectivoGateway.findUsuario(userId)
                .orElseThrow(() -> new PermisoEfectivoException("Cannot find Usuario with id: " + userId));

        Set<String> claves = new TreeSet<>();

        // 1) Permisos heredados de los roles asignados al usuario.
        for (Long rolId : permisoEfectivoGateway.findRolIdsByUserId(userId)) {
            for (PermisoEfectivoPermiso permiso : permisoEfectivoGateway.findPermisosByRolId(rolId)) {
                if (isActivo(permiso)) {
                    claves.add(permiso.getClave());
                }
            }
        }

        // 2) Overrides individuales: 1 otorga, 0 revoca (pisa lo heredado del rol).
        for (PermisoEfectivoOverride override : permisoEfectivoGateway.findOverridesByUserId(userId)) {
            PermisoEfectivoPermiso permiso = override.getPermiso();
            if (permiso == null || permiso.getClave() == null) {
                continue;
            }
            if (override.getOtorgado() != null && override.getOtorgado() == 1) {
                if (isActivo(permiso)) {
                    claves.add(permiso.getClave());
                }
            } else {
                claves.remove(permiso.getClave());
            }
        }

        // 3) Puente de compatibilidad con los flags legacy de usuario (no se migran datos).
        addLegacy(claves, "administrador.panel", usuario.getAdministrador());
        addLegacy(claves, "chequeras.imprimir", usuario.getImprimeChequera());
        addLegacy(claves, "chequeras.numero_manual", usuario.getNumeroOpManual());
        addLegacy(claves, "chequeras.habilitar_eliminacion", usuario.getHabilitaOpEliminacion());
        addLegacy(claves, "chequeras.eliminar", usuario.getEliminaChequera());
        addLegacy(claves, "chequeras.modificar", usuario.getModificaChequera());
        addLegacy(claves, "pagos.comprobantes.anular_op", usuario.getHabilitaOpEliminacion());

        return PermisoEfectivo.builder()
                .userId(userId)
                .permisos(List.copyOf(claves))
                .build();
    }

    private boolean isActivo(PermisoEfectivoPermiso permiso) {
        return permiso != null && permiso.getClave() != null
                && permiso.getActivo() != null && permiso.getActivo() == 1;
    }

    private void addLegacy(Set<String> claves, String clave, Byte flag) {
        if (flag != null && flag == 1) {
            claves.add(clave);
        }
    }
}
