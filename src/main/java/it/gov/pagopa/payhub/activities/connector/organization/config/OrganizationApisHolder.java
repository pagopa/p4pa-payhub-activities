package it.gov.pagopa.payhub.activities.connector.organization.config;

import it.gov.pagopa.payhub.activities.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.activities.connector.organization.mapper.OrganizationErrorDTOMapper;
import it.gov.pagopa.pu.organization.client.generated.*;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationErrorDTO;
import it.gov.pagopa.pu.organization.generated.ApiClient;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.json.JsonMapper;

@Lazy
@Service
public class OrganizationApisHolder {
    private final BrokerEntityControllerApi brokerEntityControllerApi;
    private final BrokerSearchControllerApi brokerSearchControllerApi;
    private final OrganizationSearchControllerApi organizationSearchControllerApi;
    private final OrganizationEntityControllerApi organizationEntityControllerApi;
    private final OrganizationApi organizationApi;
    private final TaxonomyApi taxonomyApi;
    private final OrganizationSilServiceApi orgSilServiceApi;
    private final OrgSilServiceSearchControllerApi orgSilServiceSearchControllerApi;
    private final BrokerConfigurationEntityControllerApi brokerConfigurationEntityControllerApi;
    private final BrokerConfigurationApi brokerConfigurationApi;

    private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

    public OrganizationApisHolder(
        OrganizationApiClientConfig clientConfig,
        RestClient.Builder restClientBuilder,
        JsonMapper jsonMapper
    ) {
        RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
                new HttpClientErrorJsonBodyHandler<>(jsonMapper, "ORGANIZATION", OrganizationErrorDTO.class, OrganizationErrorDTOMapper::map));
        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());
        apiClient.setBearerToken(bearerTokenHolder::get);

        this.brokerEntityControllerApi = new BrokerEntityControllerApi(apiClient);
        this.brokerSearchControllerApi = new BrokerSearchControllerApi(apiClient);
        this.organizationSearchControllerApi = new OrganizationSearchControllerApi(apiClient);
        this.organizationEntityControllerApi = new OrganizationEntityControllerApi(apiClient);
        this.taxonomyApi = new TaxonomyApi(apiClient);
        this.organizationApi = new OrganizationApi(apiClient);
        this.orgSilServiceApi = new OrganizationSilServiceApi(apiClient);
        this.orgSilServiceSearchControllerApi = new OrgSilServiceSearchControllerApi(apiClient);
        this.brokerConfigurationEntityControllerApi = new BrokerConfigurationEntityControllerApi(apiClient);
        this.brokerConfigurationApi = new BrokerConfigurationApi(apiClient);
    }

    @PreDestroy
    public void unload(){
        bearerTokenHolder.remove();
    }

    /** It will return a {@link OrganizationSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public OrganizationSearchControllerApi getOrganizationSearchControllerApi(String accessToken){
        return getApi(accessToken, organizationSearchControllerApi);
    }
    /** It will return a {@link OrganizationEntityControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public OrganizationEntityControllerApi getOrganizationEntityControllerApi(String accessToken){
        return getApi(accessToken, organizationEntityControllerApi);
    }

    /** It will return a {@link BrokerEntityControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public BrokerEntityControllerApi getBrokerEntityControllerApi(String accessToken){
        return getApi(accessToken, brokerEntityControllerApi);
    }

    /** It will return a {@link BrokerSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public BrokerSearchControllerApi getBrokerSearchControllerApi(String accessToken){
        return getApi(accessToken, brokerSearchControllerApi);
    }

    /**
     * It will return a {@link TaxonomyApi} instrumented with the provided accessToken. Use null if auth is not required.
     */
    public TaxonomyApi getTaxonomyApi(String accessToken){
        return getApi(accessToken, taxonomyApi);
    }

    /**
     * It will return a {@link OrganizationSilServiceApi} instrumented with the provided accessToken. Use null if auth is not required.
     */
    public OrganizationSilServiceApi getOrganizationSilServiceApi(String accessToken){
        return getApi(accessToken, orgSilServiceApi);}

    /**
     * It will return a {@link OrgSilServiceSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required.
     */
    public OrgSilServiceSearchControllerApi getOrgSilServiceSearchControllerApi(String accessToken){
        return getApi(accessToken, orgSilServiceSearchControllerApi);}

    /**
     * It will return a {@link OrganizationApi} instrumented with the provided accessToken. Use null if auth is not required.
     */
    public OrganizationApi getOrganizationApi(String accessToken){
        return getApi(accessToken, organizationApi);
    }

    /**
     * It will return a {@link BrokerConfigurationEntityControllerApi} instrumented with the provided accessToken. Use null if auth is not required.
     */
    public BrokerConfigurationEntityControllerApi getBrokerConfigurationEntityControllerApi(String accessToken){
        return getApi(accessToken, brokerConfigurationEntityControllerApi);
    }

    /**
     * It will return a {@link BrokerConfigurationApi} instrumented with the provided accessToken. Use null if auth is not required.
     */
    public BrokerConfigurationApi getBrokerConfigurationApi(String accessToken){
        return getApi(accessToken, brokerConfigurationApi);
    }

    private <T> T getApi(String accessToken, T api) {
        bearerTokenHolder.set(accessToken);
        return api;
    }
}
