package io.github.natalia_stepanov_dev.logistics.planner.intake;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentApi;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentConflictException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ErpIntakeController {

    private final ShipmentApi shipments;

    ErpIntakeController(ShipmentApi shipments) {
        this.shipments = shipments;
    }

    @PostMapping("/api/v1/inbound/erp")
    ResponseEntity<RegistrationResponse> register(@Valid @RequestBody ErpShipmentOrder order) {
        var registration = shipments.register(order.toCommand());
        var status = registration.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(new RegistrationResponse(registration.shipmentNumber()));
    }

    @ExceptionHandler(ShipmentConflictException.class)
    ProblemDetail conflict(ShipmentConflictException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    // the rejected value is not returned because it can contain personal data
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException exception) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Order has invalid fields");
        problem.setProperty("errors", exception.getFieldErrors().stream()
            .map(error -> new FieldProblem(error.getField(), error.getDefaultMessage()))
            .toList());
        return problem;
    }

    record RegistrationResponse(String shipmentNumber) {
    }

    record FieldProblem(String field, String message) {
    }

}
