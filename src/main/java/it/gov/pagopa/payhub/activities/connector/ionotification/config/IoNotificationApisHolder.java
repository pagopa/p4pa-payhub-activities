package it.gov.pagopa.payhub.activities.connector.ionotification.config;

import it.gov.pagopa.payhub.activities.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.activities.connector.ionotification.mapper.IoNotificationErrorDTOMapper;
import it.gov.pagopa.pu.ionotification.client.generated.IoNotificationApi;
import it.gov.pagopa.pu.ionotification.dto.generated.IoNotificationErrorDTO;
import it.gov.pagopa.pu.ionotification.generated.ApiClient;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.json.JsonMapper;

@Lazy
@Service
public class IoNotificationApisHolder {

    private final IoNotificationApi ioNotificationApi;

    private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

    public IoNotificationApisHolder(
            IoNotificationApiClientConfig clientConfig,
            RestClient.Builder restClientBuilder,
            JsonMapper jsonMapper
    ) {
        RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
                new HttpClientErrorJsonBodyHandler<>(jsonMapper, "IO-NOTIFICATION", IoNotificationErrorDTO.class, IoNotificationErrorDTOMapper::map));
        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());
        apiClient.setBearerToken(bearerTokenHolder::get);

        this.ioNotificationApi = new IoNotificationApi(apiClient);
    }

    @PreDestroy
    public void unload(){
        bearerTokenHolder.remove();
    }

    /** It will return a {@link IoNotificationApi} instrumented with the provided accessToken. Use null if auth is not required */
    public IoNotificationApi getIoNotificationApi(String accessToken){
        return getApi(accessToken, ioNotificationApi);
    }

    private <T> T getApi(String accessToken, T api) {
        bearerTokenHolder.set(accessToken);
        return api;
    }
}
