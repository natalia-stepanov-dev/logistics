package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import java.math.BigDecimal;

public record RegisterShipment(
    SourceChannel sourceChannel,
    String externalRef,
    String senderName,
    Recipient recipient,
    Load load,
    Product product) {

    public RegisterShipment {
        externalRef = externalRef.strip();
    }

    public record Recipient(String name, String street, String zip, String city) {
    }

    public record Load(BigDecimal loadingMeters, int weightKg) {
    }

}
