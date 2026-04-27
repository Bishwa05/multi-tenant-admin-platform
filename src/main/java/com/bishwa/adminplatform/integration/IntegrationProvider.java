package com.bishwa.adminplatform.integration;

import java.util.Map;

public interface IntegrationProvider {

    String providerKey();

    IntegrationResult push(IntegrationConfig config, Map<String, Object> payload);
}
