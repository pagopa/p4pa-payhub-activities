package it.gov.pagopa.payhub.activities.connector.sendnotification.config;

import it.gov.pagopa.payhub.activities.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.activities.connector.sendnotification.mapper.SendNotificationErrorDTOMapper;
import it.gov.pagopa.pu.sendnotification.client.generated.*;
import it.gov.pagopa.pu.sendnotification.dto.generated.SendNotificationErrorDTO;
import it.gov.pagopa.pu.sendnotification.generated.ApiClient;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Lazy
@Service
public class SendApisHolder {

    private final SendApi sendApi;
    private final NotificationApi sendNotificationAPI;
    private final StreamsApi streamsApi;
    private final CampaignApi campaignApi;
    private final PaymentsApi paymentsApi;

    private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

    public SendApisHolder(
        SendApiClientConfig clientConfig,
        RestClient.Builder restClientBuilder,
        JsonMapper jsonMapper
    ) {
        RestClient restClient = clientConfig.buildRestClient(restClientBuilder, new HttpClientErrorJsonBodyHandler<>(jsonMapper, "SEND-NOTIFICATION",
                SendNotificationErrorDTO.class, SendNotificationErrorDTOMapper::map));

        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());
        apiClient.setBearerToken(bearerTokenHolder::get);

        this.sendApi = new SendApi(apiClient);
        this.sendNotificationAPI = new NotificationApi(apiClient);
        this.streamsApi = new StreamsApi(apiClient);
        this.campaignApi = new CampaignApi(apiClient);
        this.paymentsApi = new PaymentsApi(apiClient);
    }

    @PreDestroy
    public void unload(){
        bearerTokenHolder.remove();
    }

    /** It will return a {@link SendApi} instrumented with the provided accessToken. Use null if auth is not required */
    public SendApi getSendApi(String accessToken){
        return getApi(accessToken, sendApi);
    }

    /** It will return a {@link NotificationApi} instrumented with the provided accessToken. Use null if auth is not required */
    public NotificationApi getSendNotificationApi(String accessToken){
        return getApi(accessToken, sendNotificationAPI);
    }

    /** It will return a {@link StreamsApi} instrumented with the provided accessToken. Use null if auth is not required */
    public StreamsApi getSendStreamsApi(String accessToken){
        return getApi(accessToken, streamsApi);
    }

    /** It will return a {@link CampaignApi} instrumented with the provided accessToken. Use null if auth is not required */
    public CampaignApi getCampaignApi(String accessToken) {
        return getApi(accessToken, campaignApi);
    }

    /** It will return a {@link PaymentsApi} instrumented with the provided accessToken. Use null if auth is not required */
    public PaymentsApi getPaymentsApi(String accessToken) {
        return getApi(accessToken, paymentsApi);
    }

    private <T> T getApi(String accessToken, T api) {
        bearerTokenHolder.set(accessToken);
        return api;
    }

}
