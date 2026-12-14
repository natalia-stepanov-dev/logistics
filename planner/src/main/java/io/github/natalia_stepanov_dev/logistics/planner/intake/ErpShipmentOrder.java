package io.github.natalia_stepanov_dev.logistics.planner.intake;

import java.math.BigDecimal;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.Product;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.RegisterShipment;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.SourceChannel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// max sizes come from the columns in V2__create_shipment_table.sql
record ErpShipmentOrder(
    @NotBlank @Size(max = 50) String deliveryNoteNumber,
    @NotNull @Valid Sender sender,
    @NotNull @Valid Recipient recipient,
    @NotNull @Valid Load load,
    @NotNull Product product) {

    record Sender(@NotBlank @Size(max = 100) String name) {
    }

    record Recipient(@NotBlank @Size(max = 100) String name, @NotNull @Valid Address address) {
    }

    record Address(
        @NotBlank @Size(max = 100) String street,
        @NotNull @Pattern(regexp = "[0-9]{5}") String zip,
        @NotBlank @Size(max = 100) String city) {
    }

    record Load(
        @NotNull @Positive @Digits(integer = 3, fraction = 2) BigDecimal loadingMeters,
        @Positive int weightKg) {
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
