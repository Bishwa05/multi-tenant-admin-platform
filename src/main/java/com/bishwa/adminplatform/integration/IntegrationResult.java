package com.bishwa.adminplatform.integration;

public record IntegrationResult(boolean success, int statusCode, String detail) {
}
