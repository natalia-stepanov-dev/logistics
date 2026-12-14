package io.github.natalia_stepanov_dev.logistics.planner.intake;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import com.jayway.jsonpath.JsonPath;
import io.github.natalia_stepanov_dev.logistics.planner.TestcontainersConfiguration;
import org.junit.jupiter.api.RepeatedTest;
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
        var number = numberOf(send(order));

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
        var number = numberOf(send(order));

        var withSpaces = (ObjectNode) jsonMapper.readTree(order);
        String deliveryNote = JsonPath.read(order, "$.deliveryNoteNumber");
        withSpaces.put("deliveryNoteNumber", " " + deliveryNote + " ");

        assertThat(send(withSpaces.toString()))
            .hasStatus(HttpStatus.OK)
            .bodyJson().extractingPath("$.shipmentNumber").isEqualTo(number);
    }

    @Test
    void rejectsWrongZipWithoutReturningIt() throws IOException {
        var order = (ObjectNode) jsonMapper.readTree(erpOrderWithNewDeliveryNote());
        ((ObjectNode) order.get("recipient").get("address")).put("zip", "123456");

        var result = send(order.toString());

        assertThat(result)
            .hasStatus(HttpStatus.BAD_REQUEST)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
            .bodyJson().extractingPath("$.errors[*].field").asArray().contains("recipient.address.zip");

        assertThat(result).bodyText().doesNotContain("123456");
    }

    @Test
    void rejectsOrderWithoutRecipient() throws IOException {
        var order = (ObjectNode) jsonMapper.readTree(erpOrderWithNewDeliveryNote());
        order.remove("recipient");

        assertThat(send(order.toString()))
            .hasStatus(HttpStatus.BAD_REQUEST)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
            .bodyJson().extractingPath("$.errors[*].field").asArray().contains("recipient");
    }

    @Test
    void rejectsUnknownProduct() throws IOException {
        var order = (ObjectNode) jsonMapper.readTree(erpOrderWithNewDeliveryNote());
        order.put("product", "EXPRESS");

        assertThat(send(order.toString()))
            .hasStatus(HttpStatus.BAD_REQUEST)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @RepeatedTest(5)
    void registersParallelDuplicatesOnce() throws Exception {
        var order = erpOrderWithNewDeliveryNote();
        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                start.await();
                return send(order);
            });
            var second = executor.submit(() -> {
                start.await();
                return send(order);
            });
            start.countDown();

            var a = first.get();
            var b = second.get();
            assertThat(List.of(a.getResponse().getStatus(), b.getResponse().getStatus()))
                .containsExactlyInAnyOrder(201, 200);
            assertThat(numberOf(a)).isEqualTo(numberOf(b));
        }
    }

    private MvcTestResult send(String order) {
        return mvc.post().uri("/api/v1/inbound/erp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(order)
            .exchange();
    }

    private String numberOf(MvcTestResult result) throws IOException {
        return JsonPath.read(result.getResponse().getContentAsString(), "$.shipmentNumber");
    }

    // Each test uses its own delivery note number, so tests do not depend on each other.
    private String erpOrderWithNewDeliveryNote() throws IOException {
        var order = (ObjectNode) jsonMapper.readTree(erpOrder.getInputStream());
        order.put("deliveryNoteNumber", "LS-" + UUID.randomUUID());
        return order.toString();
    }

}
