package io.github.natalia_stepanov_dev.logistics.planner.tracking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import io.github.natalia_stepanov_dev.logistics.planner.TestcontainersConfiguration;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.Product;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.RegisterShipment;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentApi;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentRegistered;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentStatus;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.SourceChannel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TrackingTests {

    private static final String SENDER_NAME = "Muster Maschinenbau GmbH";
    private static final String RECIPIENT_NAME = "Werkstatt Beispiel GmbH";
    private static final String STREET = "Industriestraße 12";
    private static final String ZIP = "86150";
    private static final String CITY = "Augsburg";

    @Autowired
    MockMvcTester mvc;

    @Autowired
    ShipmentApi shipments;

    @Autowired
    TrackingEventRepository trackingEvents;

    @Test
    void showsRegisteredStatusWithoutRecipientData() {
        var number = registerShipment();
        waitUntilTracked(number);

        var result = track(number, ZIP);

        assertThat(result).bodyJson().extractingPath("$.shipmentNumber").isEqualTo(number);
        assertThat(result).bodyJson().extractingPath("$.events[0].status").isEqualTo("REGISTERED");
        assertThat(result).bodyJson().extractingPath("$.events[0].occurredAt").isNotNull();
        assertThat(result).bodyText().doesNotContain(SENDER_NAME, RECIPIENT_NAME, STREET, CITY);
    }

    @Test
    void answersNotFoundForWrongZip() {
        var number = registerShipment();
        waitUntilTracked(number);

        assertThat(track(number, "10115"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void answersNotFoundForUnknownNumber() {
        // the number sequence starts at 1
        assertThat(track("NP0000000000", ZIP))
            .hasStatus(HttpStatus.NOT_FOUND)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void savesRepeatedEventOnce() {
        // not a generated number, so no registered shipment has it
        var number = "NPTEST000001";
        var event = new ShipmentRegistered(number, ZIP, ShipmentStatus.REGISTERED, 1, Instant.now());

        trackingEvents.save(event);
        trackingEvents.save(event);

        assertThat(trackingEvents.findByShipmentNumberAndZip(number, ZIP)).hasSize(1);
    }

    private String registerShipment() {
        var command = new RegisterShipment(
            SourceChannel.ERP,
            "LS-" + UUID.randomUUID(),
            SENDER_NAME,
            new RegisterShipment.Recipient(RECIPIENT_NAME, STREET, ZIP, CITY),
            new RegisterShipment.Load(new BigDecimal("0.8"), 380),
            Product.STANDARD);
        return shipments.register(command).shipmentNumber();
    }

    private void waitUntilTracked(String number) {
        await().untilAsserted(() -> assertThat(track(number, ZIP)).hasStatus(HttpStatus.OK));
    }

    private MvcTestResult track(String number, String zip) {
        return mvc.get().uri("/api/v1/tracking/shipments/{number}", number)
            .param("zip", zip)
            .exchange();
    }

}
