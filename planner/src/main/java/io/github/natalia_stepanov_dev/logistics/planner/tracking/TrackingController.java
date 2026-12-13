package io.github.natalia_stepanov_dev.logistics.planner.tracking;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TrackingController {

    private final TrackingEventRepository trackingEvents;

    TrackingController(TrackingEventRepository trackingEvents) {
        this.trackingEvents = trackingEvents;
    }

    @GetMapping("/api/v1/tracking/shipments/{shipmentNumber}")
    ResponseEntity<?> track(@PathVariable String shipmentNumber, @RequestParam String zip) {
        var events = trackingEvents.findByShipmentNumberAndZip(shipmentNumber, zip);
        if (events.isEmpty()) {
            var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Shipment not found");
            return ResponseEntity.of(problem).build();
        }
        return ResponseEntity.ok(new TrackingResponse(shipmentNumber, events));
    }

    record TrackingResponse(String shipmentNumber, List<TrackingEvent> events) {
    }

}
