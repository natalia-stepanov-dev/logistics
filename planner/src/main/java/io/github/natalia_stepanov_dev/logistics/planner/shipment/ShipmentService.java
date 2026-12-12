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
    public Registration register(RegisterShipment command) {
        return shipments.findBySourceChannelAndExternalRef(command.sourceChannel(), command.externalRef())
            .map(shipment -> existing(shipment, command))
            .orElseGet(() -> create(command));
    }

    private Registration existing(Shipment shipment, RegisterShipment command) {
        if (shipment.hasSameData(command)) {
            return new Registration(shipment.shipmentNumber(), false);
        }
        throw new ShipmentConflictException(command.sourceChannel(), command.externalRef());
    }

    private Registration create(RegisterShipment command) {
        var number = "NP%010d".formatted(shipments.nextShipmentNumber());
        shipments.save(new Shipment(number, command, Instant.now()));
        return new Registration(number, true);
    }
}
