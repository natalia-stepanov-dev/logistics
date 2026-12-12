package io.github.natalia_stepanov_dev.logistics.planner.intake;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import com.jayway.jsonpath.JsonPath;

import io.github.natalia_stepanov_dev.logistics.planner.TestcontainersConfiguration;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ErpIntakeTests {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    JsonMapper jsonMapper;

    @Value("classpath:intake/erp-shipment-order.json")
    Resource erpOrder;

    @Test
    void registersShipmentAndReturnsItsNumber() throws IOException {
        var order = erpOrderWithNewDeliveryNote();

        assertThat(send(order))
            .hasStatus(HttpStatus.CREATED)
            .bodyJson().extractingPath("$.shipmentNumber").asString().matches("NP\\d{10}");
    }

    @Test
    void returnsSameNumberWhenOrderIsSentAgain() throws IOException {
        var order = erpOrderWithNewDeliveryNote();
        String number = JsonPath.read(send(order).getResponse().getContentAsString(), "$.shipmentNumber");

        assertThat(send(order))
            .hasStatus(HttpStatus.OK)
            .bodyJson().extractingPath("$.shipmentNumber").isEqualTo(number);
    }

    @Test
    void rejectsSameDeliveryNoteWithDifferentData() throws IOException {
        var order = erpOrderWithNewDeliveryNote();
        send(order);

        var changed = (ObjectNode) jsonMapper.readTree(order);
        ((ObjectNode) changed.get("load")).put("weightKg", 999);

        assertThat(send(changed.toString())).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void ignoresSpacesAroundDeliveryNoteNumber() throws IOException {
        var order = erpOrderWithNewDeliveryNote();
        String number = JsonPath.read(send(order).getResponse().getContentAsString(), "$.shipmentNumber");

        var withSpaces = (ObjectNode) jsonMapper.readTree(order);
        String deliveryNote = JsonPath.read(order, "$.deliveryNoteNumber");
        withSpaces.put("deliveryNoteNumber", " " + deliveryNote + " ");

        assertThat(send(withSpaces.toString()))
            .hasStatus(HttpStatus.OK)
            .bodyJson().extractingPath("$.shipmentNumber").isEqualTo(number);
    }

    private MvcTestResult send(String order) {
        return mvc.post().uri("/api/inbound/erp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(order)
            .exchange();
    }

    // Each test uses its own delivery note number, so tests do not depend on each other.
    private String erpOrderWithNewDeliveryNote() throws IOException {
        var order = (ObjectNode) jsonMapper.readTree(erpOrder.getInputStream());
        order.put("deliveryNoteNumber", "LS-" + UUID.randomUUID());
        return order.toString();
    }

}
