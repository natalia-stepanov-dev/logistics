package io.github.natalia_stepanov_dev.logistics.planner.intake;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentApi;

@RestController
class ErpIntakeController {

    private final ShipmentApi shipments;

    ErpIntakeController(ShipmentApi shipments) {
        this.shipments = shipments;
    }

    @PostMapping("/api/inbound/erp")
    @ResponseStatus(HttpStatus.CREATED)
    RegistrationResponse register(@RequestBody ErpShipmentOrder order) {
        return new RegistrationResponse(shipments.register(order.toCommand()));
    }

    record RegistrationResponse(String shipmentNumber) {
    }

}
