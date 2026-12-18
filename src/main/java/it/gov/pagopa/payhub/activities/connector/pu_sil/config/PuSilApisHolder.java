package it.gov.pagopa.payhub.activities.connector.pu_sil.config;

import it.gov.pagopa.payhub.activities.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.activities.connector.pu_sil.mapper.PuSilErrorDTOMapper;
import it.gov.pagopa.pu.pusil.generated.ApiClient;
import it.gov.pagopa.pu.pusil.client.generated.NotifyPaymentApi;
import it.gov.pagopa.pu.pusil.dto.generated.PuSilErrorDTO;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class PuSilApisHolder {

  private final NotifyPaymentApi notifyPaymentApi;
  private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();


  public PuSilApisHolder(
    PuSilApiClientConfig clientConfig,
    RestClient.Builder restClientBuilder,
    JsonMapper jsonMapper
  ) {
    RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
            new HttpClientErrorJsonBodyHandler<>(jsonMapper, "PU-SIL", PuSilErrorDTO.class, PuSilErrorDTOMapper::map));
    ApiClient apiClient = new ApiClient(restClient);
    apiClient.setBasePath(clientConfig.getBaseUrl());
    apiClient.setBearerToken(bearerTokenHolder::get);

    this.notifyPaymentApi = new NotifyPaymentApi(apiClient);
  }

  @PreDestroy
  public void unload(){
    bearerTokenHolder.remove();
  }

  public NotifyPaymentApi getNotifyPaymentApi(String accessToken) {
    return getApi(accessToken, notifyPaymentApi);
  }

  private <T> T getApi(String accessToken, T api) {
    bearerTokenHolder.set(accessToken);
    return api;
  }
}
