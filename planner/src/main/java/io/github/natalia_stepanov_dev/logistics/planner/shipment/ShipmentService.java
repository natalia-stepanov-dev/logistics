package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import java.time.Instant;

import org.springframework.stereotype.Service;

@Service
class ShipmentService implements ShipmentApi {

    private final ShipmentRepository shipments;

    ShipmentService(ShipmentRepository shipments) {
        this.shipments = shipments;
    }

    @Override
    public String register(RegisterShipment command) {
        var number = "NP%010d".formatted(shipments.nextShipmentNumber());
        shipments.save(new Shipment(number, command, Instant.now()));
        return number;
    }

}
