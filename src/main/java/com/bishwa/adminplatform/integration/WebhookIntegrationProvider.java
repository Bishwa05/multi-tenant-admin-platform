package com.bishwa.adminplatform.integration;

import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WebhookIntegrationProvider implements IntegrationProvider {

    private final RestClient restClient;

    public WebhookIntegrationProvider(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Override
    public String providerKey() {
        return "WEBHOOK";
    }

    @Override
    public IntegrationResult push(IntegrationConfig config, Map<String, Object> payload) {
        try {
            restClient.post()
                    .uri(config.getEndpoint())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            return new IntegrationResult(true, 200, "Dispatched successfully");
        } catch (RestClientException ex) {
            return new IntegrationResult(false, 500, ex.getMessage());
        }
    }
}
