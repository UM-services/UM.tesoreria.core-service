package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.contrato.application.exception.ContratoException;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.AjusteContrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoCursoCargoData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExternoGateway;
import um.tesoreria.core.util.Periodo;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContratoToolService {

    private final ContratoFacturaUseCase contratoFacturaService;
    private final ContratoPeriodoUseCase contratoPeriodoService;
    private final ContratoService contratoService;
    private final ContratoExternoGateway externo;

    @Transactional
    public Boolean addFactura(ContratoFactura contratofactura) {
        ContratoFactura factura = contratoFacturaService.add(contratofactura);
        List<ContratoPeriodo> periodos = contratoPeriodoService
                .findAllMarcadoByContrato(contratofactura.getContratoId());
        for (ContratoPeriodo periodo : periodos) {
            periodo.setContratoFacturaId(factura.getContratofacturaId());
            periodo.setMarcaTemporal((byte) 0);
        }
        contratoPeriodoService.saveAll(periodos);
        return true;
    }

    @Transactional
    public Boolean deleteFactura(Long contratofacturaId) {
        ContratoFactura factura = contratoFacturaService.findByContratofacturaId(contratofacturaId);
        if (factura.getPendiente() == 0) return false;
        for (ContratoPeriodo periodo : contratoPeriodoService.findAllByContratoFactura(contratofacturaId)) {
            periodo.setContratoFacturaId(null);
            contratoPeriodoService.update(periodo, periodo.getContratoPeriodoId());
        }
        contratoFacturaService.deleteByContratofacturaId(contratofacturaId);
        return true;
    }

    @Transactional
    public Boolean deleteContrato(Long contratoId) {
        log.debug("Processing ContratoToolService.deleteContrato(contratoId); {}", contratoId);
        for (ContratoPeriodo periodo : contratoPeriodoService.findAllPendienteByContrato(contratoId)) {
            contratoPeriodoService.deleteByContratoPeriodoId(periodo.getContratoPeriodoId());
        }
        contratoService.deleteContrato(contratoId);
        return true;
    }

    @Transactional
    public Boolean depuraContrato(Long contratoId) {
        Contrato contrato = contratoService.getContratoById(contratoId)
                .orElseThrow(() -> new ContratoException(contratoId));
        long desde = contrato.getDesde().getYear() * 100L + contrato.getDesde().getMonthValue();
        long hasta = contrato.getHasta().getYear() * 100L + contrato.getHasta().getMonthValue();
        for (ContratoPeriodo periodo : contratoPeriodoService.findAllPendienteByContrato(contratoId)) {
            long periodoCiclo = periodo.getAnho() * 100L + periodo.getMes();
            if (periodoCiclo < desde) {
                contratoPeriodoService.deleteByContratoPeriodoId(periodo.getContratoPeriodoId());
                externo.deleteCursosByContratoIdAndAnhoAndMes(contratoId, periodo.getAnho(), periodo.getMes());
            }
            if (periodoCiclo > hasta) {
                contratoPeriodoService.deleteByContratoPeriodoId(periodo.getContratoPeriodoId());
                externo.deleteCursosByContratoIdAndAnhoAndMes(contratoId, periodo.getAnho(), periodo.getMes());
            }
        }
        return true;
    }

    @Transactional
    public Boolean saveContrato(Contrato contrato) {
        if (contrato.getCanonMensualSinAjuste() == null
                || contrato.getCanonMensualSinAjuste().compareTo(BigDecimal.ZERO) == 0) {
            contrato.setCanonMensualSinAjuste(contrato.getCanonMensual());
        }
        contrato.setCanonMensualLetras(Tool.number2Text(contrato.getCanonMensual()));
        contrato.setCanonTotal(contrato.getCanonMensual()
                .multiply(new BigDecimal(contrato.getMeses()).setScale(2, RoundingMode.HALF_UP)));
        contrato.setCanonTotalLetras(Tool.number2Text(contrato.getCanonTotal()));
        contrato.setPrimerVencimiento(
                Tool.lastDayOfMonth(contrato.getDesde().getYear(), contrato.getDesde().getMonthValue()));
        contrato.setMesesLetras(Tool.number2TextEntero(new BigDecimal(contrato.getMeses())));
        if (contrato.getContratoId() == null) {
            contrato = contratoService.createContrato(contrato);
        } else {
            var contratoId = contrato.getContratoId();
            contrato = contratoService.updateContrato(contratoId, contrato)
                    .orElseThrow(() -> new ContratoException(contratoId));
        }
        Map<String, ContratoPeriodo> periodoKeys = contratoPeriodoService.findAllByContrato(contrato.getContratoId())
                .stream().collect(Collectors.toMap(ContratoPeriodo::periodoKey, periodo -> periodo));
        Long desde = contrato.getDesde().getYear() * 100L + contrato.getDesde().getMonthValue();
        Long hasta = contrato.getHasta().getYear() * 100L + contrato.getHasta().getMonthValue();
        List<ContratoPeriodo> periodos = new ArrayList<>();
        for (Periodo mes : Periodo.makePeriodos(desde, hasta)) {
            if (periodoKeys.containsKey(mes.periodoKey())) {
                ContratoPeriodo periodo = periodoKeys.get(mes.periodoKey());
                if (periodo.getContratoFacturaId() == null && periodo.getContratoChequeId() == null) {
                    periodo.setImporte(contrato.getCanonMensual());
                    periodos.add(periodo);
                }
            } else {
                periodos.add(ContratoPeriodo.builder().contratoId(contrato.getContratoId())
                        .anho(mes.getAnho()).mes(mes.getMes()).importe(contrato.getCanonMensual())
                        .marcaTemporal((byte) 0).build());
            }
        }
        contratoPeriodoService.saveAll(periodos);
        this.depuraContrato(contrato.getContratoId());
        return true;
    }

    @Transactional
    public Boolean resetMarcaTemporal(Long contratoId) {
        List<ContratoPeriodo> periodos = contratoPeriodoService.findAllMarcadoByContrato(contratoId);
        if (!periodos.isEmpty()) {
            for (ContratoPeriodo periodo : periodos) periodo.setMarcaTemporal((byte) 0);
            contratoPeriodoService.saveAll(periodos);
        }
        return true;
    }

    public AjusteContrato previewAjuste(OffsetDateTime referencia, BigDecimal porcentaje) {
        List<Contrato> ajustables = contratoService.getContratosAjustables(referencia);
        return proyectarAjuste(referencia, porcentaje, ajustables);
    }

    @Transactional
    public AjusteContrato aplicarAjuste(OffsetDateTime referencia, BigDecimal porcentaje) {
        List<Contrato> ajustables = contratoService.getContratosAjustables(referencia);
        AjusteContrato ajuste = proyectarAjuste(referencia, porcentaje, ajustables);
        List<Contrato> contratos = new ArrayList<>(ajustables.size());
        for (int i = 0; i < ajustables.size(); i++) {
            Contrato contrato = ajustables.get(i);
            contrato.setCanonMensual(ajuste.items().get(i).canonNuevo());
            contratos.add(contrato);
        }
        contratoService.saveAllContratos(contratos);
        return ajuste;
    }

    private AjusteContrato proyectarAjuste(OffsetDateTime referencia, BigDecimal porcentaje, List<Contrato> ajustables) {
        BigDecimal factor = BigDecimal.ONE.add(porcentaje.movePointLeft(2));
        List<AjusteContrato.Item> items = new ArrayList<>(ajustables.size());
        BigDecimal totalAntes = BigDecimal.ZERO;
        BigDecimal totalDespues = BigDecimal.ZERO;
        for (Contrato contrato : ajustables) {
            BigDecimal canonActual = oCero(contrato.getCanonMensual());
            BigDecimal canonSinAjuste = oCero(contrato.getCanonMensualSinAjuste());
            BigDecimal canonNuevo = canonSinAjuste.multiply(factor).setScale(0, RoundingMode.HALF_EVEN);
            totalAntes = totalAntes.add(canonActual);
            totalDespues = totalDespues.add(canonNuevo);
            items.add(new AjusteContrato.Item(contrato.getContratoId(), contrato.getPersonaId(),
                    contrato.getDocumentoId(), contrato.getFacultadId(), contrato.getGeograficaId(),
                    contrato.getDesde(), contrato.getHasta(), canonActual, canonSinAjuste, canonNuevo));
        }
        return new AjusteContrato(referencia, porcentaje, items, totalAntes, totalDespues);
    }

    private static BigDecimal oCero(BigDecimal valor) { return valor == null ? BigDecimal.ZERO : valor; }

    @Transactional
    public Boolean anulaEnvio(OffsetDateTime fecha, Integer envio) {
        contratoFacturaService.anularEnvio(fecha, envio);
        return true;
    }

    @Transactional
    public Boolean saveCurso(Long cursoId, Long contratoId, Integer cargoTipoId, BigDecimal horasSemanales) {
        var contrato = contratoService.getContratoById(contratoId)
                .orElseThrow(() -> new ContratoException(contratoId));
        OffsetDateTime desde = contrato.getDesde().withOffsetSameInstant(ZoneOffset.UTC);
        OffsetDateTime hasta = contrato.getHasta().withOffsetSameInstant(ZoneOffset.UTC);
        List<Periodo> periodos = Periodo.makePeriodos(desde.getYear() * 100L + desde.getMonthValue(),
                hasta.getYear() * 100L + hasta.getMonthValue());
        var cursoCargos = externo.findCursosByCursoIdAndContratoId(cursoId, contratoId);
        Map<String, ContratoCursoCargoData> asignados = cursoCargos.stream()
                .collect(Collectors.toMap(c -> c.anho() + "." + c.mes(), a -> a));
        List<ContratoCursoCargoData> cargos = new ArrayList<>();
        for (Periodo periodo : periodos) {
            String key = periodo.getAnho() + "." + periodo.getMes();
            ContratoCursoCargoData cargo;
            if (asignados.containsKey(key)) {
                cargo = asignados.get(key);
            } else {
                cargo = new ContratoCursoCargoData(null, cursoId, periodo.getAnho(), periodo.getMes(), contratoId,
                        contrato.getPersonaId(), contrato.getDocumentoId(), cargoTipoId, horasSemanales,
                        BigDecimal.ZERO, null, null, null, (byte) 0);
            }
            cargos.add(cargo);
        }
        externo.saveCursos(cargos);
        return true;
    }

    @Transactional
    public void generateCurso(Integer anho, Integer mes) {
        for (ContratoCursoCargoData cargo : externo.findCursosByAnhoAndMes(anho, mes)) {
            this.saveCurso(cargo.cursoId(), cargo.contratoId(), cargo.cargoTipoId(), cargo.horasSemanales());
        }
    }

    @Transactional
    public void deleteCurso(Long cursoCargoContratadoId) {
        ContratoCursoCargoData cargo = externo.findCurso(cursoCargoContratadoId);
        externo.deleteCursosByCursoIdAndContratoId(cargo.cursoId(), cargo.contratoId());
    }
}
