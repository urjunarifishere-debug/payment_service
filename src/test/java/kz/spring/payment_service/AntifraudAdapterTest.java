package kz.spring.payment_service;

import kz.spring.payment_service.integration.AntifraudAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AntifraudAdapterTest {

    @Test
    void ignoresNewFieldsFromExternalSystem() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://antifraud.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("http://antifraud.test/check/42"))
                .andRespond(withSuccess("""
                  {"fullName": "Айгерим Кельдиярова", "score": 95, "newField": "ignored"}
                  """, MediaType.APPLICATION_JSON));

        var adapter = new AntifraudAdapter(builder.build());
        assertThat(adapter.checkClient("42").orElseThrow().firstName()).isEqualTo("Айгерим");
    }
}