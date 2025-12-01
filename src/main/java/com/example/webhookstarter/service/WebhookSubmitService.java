package com.example.webhookstarter.service;

import com.example.webhookstarter.context.WebhookContext;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookSubmitService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookSubmitService.class);

    private final RestTemplate restTemplate;
    private final WebhookContext webhookContext;
    private final SalaryQueryService salaryQueryService;

    public WebhookSubmitService(RestTemplate restTemplate,
                                WebhookContext webhookContext,
                                SalaryQueryService salaryQueryService) {
        this.restTemplate = restTemplate;
        this.webhookContext = webhookContext;
        this.salaryQueryService = salaryQueryService;
    }

    public void submitFinalQuery() {
        String webhookUrl = webhookContext.getWebhook();
        String accessToken = webhookContext.getAccessToken();
        String finalQuery = salaryQueryService.getFinalQuery();

        if (webhookUrl == null || webhookUrl.isBlank()) {
            logger.error("Webhook URL is not available in context; skipping submission.");
            return;
        }
        if (accessToken == null || accessToken.isBlank()) {
            logger.error("Access token is not available in context; skipping submission.");
            return;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, entity, String.class);
            logger.info("Webhook submission status: {} {}", response.getStatusCodeValue(), response.getStatusCode());
            logger.info("Webhook submission response body: {}", response.getBody());
        } catch (RestClientException ex) {
            logger.error("Failed to submit final query to webhook.", ex);
        }
    }
}
