package it.gov.pagopa.payhub.activities.connector.organization.config;

import it.gov.pagopa.payhub.activities.config.json.JsonConfig;
import it.gov.pagopa.payhub.activities.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.organization.dto.generated.OrgSilServiceDTO;
import it.gov.pagopa.pu.organization.dto.generated.OrgSilServiceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrganizationApisHolderTest extends BaseApiHolderTest {

    private OrganizationApisHolder apisHolder;
    private OrganizationApiClientConfig apiClientConfig;

    @BeforeEach
    void setUp() {
        apiClientConfig = OrganizationApiClientConfig.builder()
                .baseUrl("http://example.com")
                .maxAttempts(3)
                .printBodyWhenError(true)
                .build();
        apisHolder = new OrganizationApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

        verifyApplicationNameConfiguration(apisHolder.getOrganizationApi(null));
    }

    @Test
    void testRetryConfiguration() {
        assertRetry(apiClientConfig,
                accessToken -> apisHolder.getBrokerConfigurationApi(accessToken)
                        .getBrokerEmailServerConfig(1L)
        );
    }

    @Test
    void testClientErrorHandling() {
        assertClientErrorTranscodedWithoutRetry(
                accessToken -> apisHolder.getBrokerConfigurationApi(accessToken)
                        .getBrokerEmailServerConfig(1L)
        );
    }

    @Test
    void whenGetOrganizationSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
                        .crudOrganizationsFindByIpaCode("ORGIPACODE"),
                apisHolder::unload);
    }

	@Test
	void whenGetBrokerEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
            accessToken -> apisHolder.getBrokerEntityControllerApi(accessToken)
                .crudGetBrokers(0, 2_000, null),
            apisHolder::unload);
	}

	@Test
	void whenGetOrganizationSilServiceApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
            accessToken -> apisHolder.getOrganizationSilServiceApi(accessToken)
                .createOrUpdateOrgSilService(new OrgSilServiceDTO()),
            apisHolder::unload);
	}

	@Test
	void whenGetOrgSilServiceSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
            accessToken -> apisHolder.getOrgSilServiceSearchControllerApi(accessToken)
                .crudOrgSilServicesFindAllByOrganizationIdAndServiceType(1L, OrgSilServiceType.ACTUALIZATION),
            apisHolder::unload);
	}

    @Test
    void whenGetTaxonomyApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getTaxonomyApi(accessToken)
                        .syncTaxonomies(),
                apisHolder::unload);
    }

    @Test
    void whenGetBrokerSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getBrokerSearchControllerApi(accessToken)
                        .crudBrokersFindByBrokeredOrganizationId("ORGID"),
                apisHolder::unload);
    }

    @Test
    void whenGetOrganizationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getOrganizationEntityControllerApi(accessToken)
                        .crudGetOrganization("ORGID"),
                apisHolder::unload);
    }

    @Test
    void whenGetBrokerConfigurationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getBrokerConfigurationEntityControllerApi(accessToken)
                        .crudGetBrokerconfiguration("BROKER_ID"),
                apisHolder::unload);
    }

    @Test
    void whenGetBrokerConfigurationApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getBrokerConfigurationApi(accessToken)
                        .getBrokerEmailServerConfig(1L),
                apisHolder::unload);
    }
}
