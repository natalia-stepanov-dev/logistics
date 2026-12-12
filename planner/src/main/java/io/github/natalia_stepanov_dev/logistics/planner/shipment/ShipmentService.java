package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import java.time.Instant;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
class ShipmentService implements ShipmentApi {

    private final ShipmentRepository shipments;

    ShipmentService(ShipmentRepository shipments) {
        this.shipments = shipments;
    }

    @Override
    public Registration register(RegisterShipment command) {
        return find(command)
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
        try {
            shipments.save(new Shipment(number, command, Instant.now()));
            return new Registration(number, true);
        } catch (DataIntegrityViolationException e) {
            // a parallel request saved the same delivery note first
            return find(command)
                .map(shipment -> existing(shipment, command))
                .orElseThrow(() -> e);
        }
    }

    private Optional<Shipment> find(RegisterShipment command) {
        return shipments.findBySourceChannelAndExternalRef(command.sourceChannel(), command.externalRef());
    }

}
