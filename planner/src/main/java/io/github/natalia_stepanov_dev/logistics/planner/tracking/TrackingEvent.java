package io.github.natalia_stepanov_dev.logistics.planner.tracking;

import java.time.Instant;

record TrackingEvent(String status, Instant occurredAt) {
}
