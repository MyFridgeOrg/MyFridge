package com.ai_image_processing.analysis;

import com.ai_image_processing.analysis.internal.CoraxClient;
import com.ai_image_processing.analysis.internal.CoraxProperties;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SnapshotAnalyzerTests {

    private static final String BASE_URL = "https://corax.test";
    private static final String EXECUTIONS = BASE_URL + "/v1/capabilities/cap-1/executions";

    private final CoraxProperties properties =
            new CoraxProperties(BASE_URL, "cap-1", "secret", Duration.ofMillis(1), Duration.ofSeconds(5));

    @Test
    void pollsUntilSuccessAndMapsSchemaResult() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL).defaultHeader("X-API-Key", "secret");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(EXECUTIONS))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-API-Key", "secret"))
                .andExpect(jsonPath("$.payload.blobs[0]").value("data:image/png;base64,AQID"))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"id": "exec-1", "status": "pending", "result": null}
                                """));
        server.expect(requestTo(EXECUTIONS + "/exec-1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "id": "exec-1",
                          "status": "success",
                          "result": {
                            "fridgeItems": [
                              {"name": "Milk", "quantity": "1 bottle", "expirationDate": "unknown"},
                              {"name": "Eggs", "quantity": "1 dozen", "expirationDate": "unknown"}
                            ]
                          }
                        }
                        """, MediaType.APPLICATION_JSON));

        var analyzer = new SnapshotAnalyzer(new CoraxClient(builder.build(), properties), JsonMapper.builder().build());

        FridgeItemListDTO items = analyzer.analyze(new byte[]{1, 2, 3}, "image/png");

        assertThat(items.fridgeItems()).containsExactly(
                new FridgeItemDTO("Milk", "1 bottle", "unknown"),
                new FridgeItemDTO("Eggs", "1 dozen", "unknown"));
        server.verify();
    }

    @Test
    void failsWhenExecutionFails() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(EXECUTIONS))
                .andRespond(withSuccess("""
                        {"id": "exec-2", "status": "failure", "result": null}
                        """, MediaType.APPLICATION_JSON));

        var analyzer = new SnapshotAnalyzer(new CoraxClient(builder.build(), properties), JsonMapper.builder().build());

        assertThatThrownBy(() -> analyzer.analyze(new byte[]{1}, "image/png"))
                .isInstanceOf(CoraxClient.CoraxException.class)
                .hasMessageContaining("exec-2");
    }
}
