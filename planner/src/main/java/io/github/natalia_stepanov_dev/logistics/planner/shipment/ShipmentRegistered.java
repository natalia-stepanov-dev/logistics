package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import java.time.Instant;

public record ShipmentRegistered(
    String shipmentNumber,
    String zip,
    ShipmentStatus status,
    int statusSeq,
    Instant occurredAt) {
}
