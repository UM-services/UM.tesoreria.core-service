package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieDetalleData {

    private ChequeraSerieData serie;
    private FacultadData facultad;
    private TipoChequeraData tipoChequera;
    private PersonaData persona;
    private DomicilioData domicilio;
    private LectivoData lectivo;
    private ArancelTipoData arancelTipo;
    private GeograficaData geografica;
    private List<ChequeraCuotaDetalleData> cuotas;

}
