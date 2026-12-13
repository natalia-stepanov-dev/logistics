package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import java.time.Instant;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class ShipmentService implements ShipmentApi {

    private final ShipmentRepository shipments;
    private final TransactionTemplate transactions;
    private final ApplicationEventPublisher events;

    ShipmentService(ShipmentRepository shipments, TransactionTemplate transactions, ApplicationEventPublisher events) {
        this.shipments = shipments;
        this.transactions = transactions;
        this.events = events;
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
            transactions.executeWithoutResult(status -> {
                var shipment = shipments.save(new Shipment(number, command, Instant.now()));
                events.publishEvent(shipment.registered());
            });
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
