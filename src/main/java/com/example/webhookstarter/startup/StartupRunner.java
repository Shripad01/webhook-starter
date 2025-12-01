package com.example.webhookstarter.startup;

import com.example.webhookstarter.context.WebhookContext;
import com.example.webhookstarter.model.GenerateWebhookResponse;
import com.example.webhookstarter.service.SalaryQueryService;
import com.example.webhookstarter.service.WebhookSubmitService;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class StartupRunner implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(StartupRunner.class);

    private static final String WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private final RestTemplate restTemplate;
    private final WebhookContext webhookContext;
    private final SalaryQueryService salaryQueryService;
    private final WebhookSubmitService webhookSubmitService;

    public StartupRunner(RestTemplate restTemplate,
                         WebhookContext webhookContext,
                         SalaryQueryService salaryQueryService,
                         WebhookSubmitService webhookSubmitService) {
        this.restTemplate = restTemplate;
        this.webhookContext = webhookContext;
        this.salaryQueryService = salaryQueryService;
        this.webhookSubmitService = webhookSubmitService;
    }

    @Override
    public void run(ApplicationArguments args) {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("regNo", "REG12347");
        requestBody.put("email", "john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> httpEntity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<GenerateWebhookResponse> response =
                    restTemplate.postForEntity(WEBHOOK_URL, httpEntity, GenerateWebhookResponse.class);

            GenerateWebhookResponse body = response.getBody();
            if (body != null) {
                webhookContext.setWebhook(body.getWebhook());
                webhookContext.setAccessToken(body.getAccessToken());

                logger.info("Generated webhook URL: {}", body.getWebhook());
                logger.info("Generated access token (masked): {}", maskToken(body.getAccessToken()));

                salaryQueryService.executeAndLogResults();
                webhookSubmitService.submitFinalQuery();
            } else {
                logger.warn("Received null response body from webhook generation API.");
            }
        } catch (RestClientException ex) {
            logger.error("Failed to generate webhook from remote API.", ex);
        }
    }

    private String maskToken(String token) {
        if (token == null || token.isEmpty()) {
            return "****";
        }
        int length = token.length();
        if (length <= 8) {
            return "*".repeat(length);
        }
        int visible = 4;
        String start = token.substring(0, visible);
        String end = token.substring(length - visible);
        String maskedMiddle = "*".repeat(length - 2 * visible);
        return start + maskedMiddle + end;
    }
}
