package it.gov.pagopa.payhub.activities.connector.workflowhub.config;


import it.gov.pagopa.payhub.activities.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.activities.connector.workflowhub.mapper.WorkflowErrorDTOMapper;
import it.gov.pagopa.pu.workflowhub.client.generated.DebtPositionApi;
import it.gov.pagopa.pu.workflowhub.client.generated.WorkflowApi;
import it.gov.pagopa.pu.workflowhub.dto.generated.WorkflowErrorDTO;
import it.gov.pagopa.pu.workflowhub.generated.ApiClient;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.json.JsonMapper;

@Lazy
@Service
public class WorkflowHubApisHolder {

    private final WorkflowApi workflowApi;
    private final DebtPositionApi debtPositionApi;
    private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

    public WorkflowHubApisHolder(
            WorkflowHubApiClientConfig clientConfig,
            RestClient.Builder restClientBuilder,
            JsonMapper jsonMapper
    ) {
        RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
                new HttpClientErrorJsonBodyHandler<>(jsonMapper, "WORKFLOW-HUB", WorkflowErrorDTO.class, WorkflowErrorDTOMapper::map));
        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());
        apiClient.setBearerToken(bearerTokenHolder::get);

        this.workflowApi = new WorkflowApi(apiClient);
        this.debtPositionApi = new DebtPositionApi(apiClient);
    }

    @PreDestroy
    public void unload(){
        bearerTokenHolder.remove();
    }

    /** It will return a {@link WorkflowApi} instrumented with the provided accessToken. Use null if auth is not required */
    public WorkflowApi getWorkflowHubApi(String accessToken){
        return getApi(accessToken, workflowApi);
    }

    /** It will return a {@link DebtPositionApi} instrumented with the provided accessToken. Use null if auth is not required */
    public DebtPositionApi getDebtPositionApi(String accessToken) {
        return getApi(accessToken, debtPositionApi);
    }

    private <T> T getApi(String accessToken, T api) {
        bearerTokenHolder.set(accessToken);
        return api;
    }
}
