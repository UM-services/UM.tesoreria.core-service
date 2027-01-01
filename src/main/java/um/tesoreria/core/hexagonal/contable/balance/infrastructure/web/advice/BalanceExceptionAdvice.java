package um.tesoreria.core.hexagonal.contable.balance.infrastructure.web.advice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorErrorResponse;
import um.tesoreria.core.hexagonal.contable.balance.infrastructure.web.controller.BalanceController;

@RestControllerAdvice(assignableTypes = BalanceController.class)
public class BalanceExceptionAdvice {

    @ExceptionHandler(MayorConsultaException.class)
    public ResponseEntity<MayorErrorResponse> mayor(MayorConsultaException ex) {
        var status = ex.getCodigo().status();
        return ResponseEntity.status(status)
                .body(new MayorErrorResponse(status.value(), status.getReasonPhrase(), ex.getCodigo().name(),
                        ex.getMessage()));
    }
}
