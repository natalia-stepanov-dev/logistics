package io.github.natalia_stepanov_dev.logistics.planner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class PlannerApplicationTests {

    @Autowired
    MockMvcTester mvc;

    @Test
    void contextLoads() {
    }

    @Test
    void servesOpenApiDocs() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk();
    }

}
