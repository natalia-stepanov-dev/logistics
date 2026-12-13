package io.github.natalia_stepanov_dev.logistics.planner.tracking;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentRegistered;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class TrackingEventRepository {

    private static final Logger log = LoggerFactory.getLogger(TrackingEventRepository.class);

    private final JdbcClient jdbc;

    TrackingEventRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    void save(ShipmentRegistered event) {
        var inserted = jdbc.sql("""
                INSERT INTO tracking.tracking_event (shipment_number, zip, status, status_seq, occurred_at)
                SELECT :shipmentNumber, :zip, :status, :statusSeq, :occurredAt
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM tracking.tracking_event WITH (UPDLOCK, HOLDLOCK)
                    WHERE shipment_number = :shipmentNumber AND status_seq = :statusSeq)
                """)
            .param("shipmentNumber", event.shipmentNumber())
            .param("zip", event.zip())
            .param("status", event.status().name())
            .param("statusSeq", event.statusSeq())
            .param("occurredAt", event.occurredAt().atOffset(ZoneOffset.UTC))
            .update();
        if (inserted == 0) {
            log.info("Tracking event {} #{} was delivered again", event.shipmentNumber(), event.statusSeq());
        }
    }

    List<TrackingEvent> findByShipmentNumberAndZip(String shipmentNumber, String zip) {
        return jdbc.sql("""
                SELECT status, occurred_at
                FROM tracking.tracking_event
                WHERE shipment_number = :shipmentNumber AND zip = :zip
                ORDER BY status_seq
                """)
            .param("shipmentNumber", shipmentNumber)
            .param("zip", zip)
            .query((row, rowNumber) -> new TrackingEvent(
                row.getString("status"),
                row.getObject("occurred_at", OffsetDateTime.class).toInstant()))
            .list();
    }

}
