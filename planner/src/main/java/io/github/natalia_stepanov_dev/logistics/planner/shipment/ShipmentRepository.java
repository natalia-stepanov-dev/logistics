package io.github.natalia_stepanov_dev.logistics.planner.shipment;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface ShipmentRepository extends Repository<Shipment, Long> {

    Shipment save(Shipment shipment);

    @Query(value = "SELECT NEXT VALUE FOR shipment.shipment_number_seq", nativeQuery = true)
    long nextShipmentNumber();
}
