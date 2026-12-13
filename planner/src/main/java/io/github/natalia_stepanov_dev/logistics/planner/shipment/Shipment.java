package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(schema = "shipment")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String shipmentNumber;
    private String externalRef;

    @Enumerated(EnumType.STRING)
    private SourceChannel sourceChannel;

    private String senderName;
    private String recipientName;
    private String street;
    private String zip;
    private String city;
    private BigDecimal loadingMeters;
    private int weightKg;

    @Enumerated(EnumType.STRING)
    private Product product;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    private int statusSeq;

    @Version
    private long version;

    private Instant createdAt;
    private Instant updatedAt;

    // JPA needs a no-argument constructor
    protected Shipment() {
    }

    Shipment(String shipmentNumber, RegisterShipment command, Instant now) {
        this.shipmentNumber = shipmentNumber;
        this.externalRef = command.externalRef();
        this.sourceChannel = command.sourceChannel();
        this.senderName = command.senderName();
        this.recipientName = command.recipient().name();
        this.street = command.recipient().street();
        this.zip = command.recipient().zip();
        this.city = command.recipient().city();
        this.loadingMeters = command.load().loadingMeters();
        this.weightKg = command.load().weightKg();
        this.product = command.product();
        this.status = ShipmentStatus.REGISTERED;
        this.statusSeq = 1;
        this.createdAt = now;
        this.updatedAt = now;
    }

    boolean hasSameData(RegisterShipment command) {
        return senderName.equals(command.senderName())
            && recipientName.equals(command.recipient().name())
            && street.equals(command.recipient().street())
            && zip.equals(command.recipient().zip())
            && city.equals(command.recipient().city())
            && loadingMeters.compareTo(command.load().loadingMeters()) == 0
            && weightKg == command.load().weightKg()
            && product == command.product();
    }

    ShipmentRegistered registered() {
        return new ShipmentRegistered(shipmentNumber, zip, status, statusSeq, createdAt);
    }

    String shipmentNumber() {
        return shipmentNumber;
    }

}
