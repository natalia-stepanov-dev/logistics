package io.github.natalia_stepanov_dev.logistics.planner.intake;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentConflictException;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentApi;

@RestController
class ErpIntakeController {

    private final ShipmentApi shipments;

    ErpIntakeController(ShipmentApi shipments) {
        this.shipments = shipments;
    }

    @PostMapping("/api/inbound/erp")
    ResponseEntity<RegistrationResponse> register(@RequestBody ErpShipmentOrder order) {
        var registration = shipments.register(order.toCommand());
        var status = registration.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(new RegistrationResponse(registration.shipmentNumber()));
    }

    @ExceptionHandler(ShipmentConflictException.class)
    ProblemDetail conflict(ShipmentConflictException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    record RegistrationResponse(String shipmentNumber) {
    }

}
