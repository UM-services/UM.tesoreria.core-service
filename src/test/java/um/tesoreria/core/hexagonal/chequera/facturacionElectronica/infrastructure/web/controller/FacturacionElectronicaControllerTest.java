package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.FacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.DelegacionFacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.mapper.FacturacionElectronicaDtoMapper;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;

import static org.mockito.Mockito.when;

@WebMvcTest({FacturacionElectronicaController.class, ChequeraFacturacionElectronicaController.class,
        ReciboMessageCheckController.class})
@Import(FacturacionElectronicaDtoMapper.class)
class FacturacionElectronicaControllerTest {

    @Autowired
    MockMvcTester mockMvc;
    @MockitoBean
    FacturacionElectronicaService facturacionElectronicaService;
    @MockitoBean
    DelegacionFacturacionElectronicaService delegacionFacturacionElectronicaService;
    @MockitoBean
    FindPagosByChequeraUseCase findPagosByChequeraUseCase;
    @MockitoBean
    GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    @MockitoBean
    GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    @MockitoBean
    um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.ReciboMessageCheckService reciboMessageCheckService;

    @Test
    void lasRutasLegacyDeFacturacionSiguenRespondiendo() {
        when(facturacionElectronicaService.existsByChequeraPagoId(7L)).thenReturn(true);
        mockMvc.get().uri("/api/tesoreria/core/facturacionElectronica/pago/7/existe")
                .assertThat().hasStatusOk().bodyJson().extractingPath("$").isEqualTo(true);
        when(delegacionFacturacionElectronicaService.findByChequeraId(1L))
                .thenThrow(new um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception
                        .ChequeraFacturacionElectronicaException(1L, true));
        mockMvc.get().uri("/api/tesoreria/core/chequeraFacturacionElectronica/chequera/1")
                .assertThat().hasStatus(400);
    }
}
