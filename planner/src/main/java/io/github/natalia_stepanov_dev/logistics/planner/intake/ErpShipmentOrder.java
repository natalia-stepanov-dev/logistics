package io.github.natalia_stepanov_dev.logistics.planner.intake;

import java.math.BigDecimal;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.Product;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.RegisterShipment;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.SourceChannel;

record ErpShipmentOrder(
    String deliveryNoteNumber,
    Sender sender,
    Recipient recipient,
    Load load,
    Product product) {

    record Sender(String name) {
    }

    record Recipient(String name, Address address) {
    }

    record Address(String street, String zip, String city) {
    }

    record Load(BigDecimal loadingMeters, int weightKg) {
    }

    RegisterShipment toCommand() {
        return new RegisterShipment(
            SourceChannel.ERP,
            deliveryNoteNumber,
            sender.name(),
            new RegisterShipment.Recipient(
                recipient.name(),
                recipient.address().street(),
                recipient.address().zip(),
                recipient.address().city()),
            new RegisterShipment.Load(load.loadingMeters(), load.weightKg()),
            product);
    }

}
