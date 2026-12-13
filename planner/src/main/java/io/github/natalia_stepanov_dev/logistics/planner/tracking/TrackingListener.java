package io.github.natalia_stepanov_dev.logistics.planner.tracking;

import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentRegistered;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class TrackingListener {

    private final TrackingEventRepository trackingEvents;

    TrackingListener(TrackingEventRepository trackingEvents) {
        this.trackingEvents = trackingEvents;
    }

    @ApplicationModuleListener(id = "tracking.shipment-registered")
    void on(ShipmentRegistered event) {
        trackingEvents.save(event);
    }

}
