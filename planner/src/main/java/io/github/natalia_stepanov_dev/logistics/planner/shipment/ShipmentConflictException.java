package io.github.natalia_stepanov_dev.logistics.planner.shipment;

public class ShipmentConflictException extends RuntimeException {

    ShipmentConflictException(SourceChannel sourceChannel, String externalRef) {
        super("%s delivery note %s is already registered with other data".formatted(sourceChannel, externalRef));
    }

}
