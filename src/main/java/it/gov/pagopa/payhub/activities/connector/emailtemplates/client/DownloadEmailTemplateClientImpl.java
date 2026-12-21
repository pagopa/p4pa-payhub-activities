package it.gov.pagopa.payhub.activities.connector.emailtemplates.client;

import it.gov.pagopa.payhub.activities.enums.EmailTemplateName;
import it.gov.pagopa.payhub.activities.exception.RetryableActivityException;
import it.gov.pagopa.payhub.activities.performancelogger.RestInvokePerformanceLogger;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Slf4j
@Lazy
@Service
public class DownloadEmailTemplateClientImpl implements DownloadEmailTemplateClient {

    private final String templateRepoBaseUrl;
    private final RestClient restClient;

    public DownloadEmailTemplateClientImpl(
            @Value("${spring.application.name}") String applicationName,
            @Value("${mail.template.repo-base-url}") String templateRepoBaseUrl,
            RestClient.Builder restClientBuilder
    ) {
        CloseableHttpClient httpClient = HttpClients.custom()
                .disableRedirectHandling()
                .build();
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        this.restClient = restClientBuilder
                .requestFactory(factory)
                .requestInterceptors(interceptors -> interceptors.add(new RestInvokePerformanceLogger(applicationName)))
                .build();
        this.templateRepoBaseUrl = templateRepoBaseUrl;
    }

    @Override
    public Optional<byte[]> downloadEmailTemplate(String brokerExternalId, EmailTemplateName templateName, String relativeFilePath) {
        if(relativeFilePath==null) {
            return Optional.empty();
        }
        String templateFileUrl = buildTemplateFileRepoUrl(brokerExternalId, templateName, relativeFilePath);
        try {
            return Optional.ofNullable(restClient.get().uri(templateFileUrl).retrieve().body(byte[].class));
        } catch (HttpClientErrorException.NotFound e) {
            log.info("Template {} not found in repo {}: {}", templateName, templateFileUrl, e.getMessage());
            return Optional.empty();
        } catch (RestClientException e) {
            log.error("Error in GET call to URI \"{}\": {}", templateFileUrl, e.getMessage());
            throw new RetryableActivityException("EMAIL_TEMPLATE_FETCH_ERROR", "Error in GET call to URI \"%s\"".formatted(templateFileUrl), e);
        }
    }

    private String buildTemplateFileRepoUrl(String brokerExternalId, EmailTemplateName templateName, String relativeFilePath) {
        return StringUtils.joinWith("/", templateRepoBaseUrl, brokerExternalId, templateName.name(), relativeFilePath);
    }
}
