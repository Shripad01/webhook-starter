package com.example.webhookstarter.startup;

import com.example.webhookstarter.context.WebhookContext;
import com.example.webhookstarter.service.SalaryQueryService;
import com.example.webhookstarter.service.WebhookSubmitService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.mockito.Mockito.mock;

class StartupRunnerTest {

    @Test
    void startupRunnerPopulatesWebhookContextFromApiResponse() throws Exception {
        RestTemplate restTemplate = new RestTemplateBuilder().build();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);

        String expectedWebhook = "https://example.com/webhook";
        String expectedToken = "token-123";
        String responseJson = "{" +
                "\"webhook\":\"" + expectedWebhook + "\"," +
                "\"accessToken\":\"" + expectedToken + "\"" +
                "}";

        server.expect(requestTo("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        WebhookContext webhookContext = new WebhookContext();
        SalaryQueryService salaryQueryService = mock(SalaryQueryService.class);
        WebhookSubmitService webhookSubmitService = mock(WebhookSubmitService.class);

        StartupRunner startupRunner = new StartupRunner(restTemplate, webhookContext, salaryQueryService, webhookSubmitService);

        startupRunner.run(new DefaultApplicationArguments(new String[]{}));

        server.verify();

        assertThat(webhookContext.getWebhook()).isEqualTo(expectedWebhook);
        assertThat(webhookContext.getAccessToken()).isEqualTo(expectedToken);
    }
}
