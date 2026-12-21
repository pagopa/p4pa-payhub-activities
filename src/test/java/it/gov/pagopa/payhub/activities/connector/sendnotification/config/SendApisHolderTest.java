package it.gov.pagopa.payhub.activities.connector.sendnotification.config;

import it.gov.pagopa.payhub.activities.config.json.JsonConfig;
import it.gov.pagopa.payhub.activities.connector.BaseApiHolderTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SendApisHolderTest extends BaseApiHolderTest {

    private SendApisHolder apisHolder;
    private SendApiClientConfig apiClientConfig;

    @BeforeEach
    void init() {
        apiClientConfig = SendApiClientConfig.builder()
                .baseUrl("http://example.com")
                .maxAttempts(3)
                .printBodyWhenError(true)
                .build();
        apisHolder = new SendApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

        verifyApplicationNameConfiguration(apisHolder.getCampaignApi(null));
    }

    @Test
    void testRetryConfiguration() {
        assertRetry(apiClientConfig,
                accessToken -> apisHolder.getSendStreamsApi(accessToken)
                        .getStream("sendStreamId")
        );
    }

    @Test
    void testClientErrorHandling() {
        assertClientErrorTranscodedWithoutRetry(
                accessToken -> apisHolder.getSendStreamsApi(accessToken)
                        .getStream("sendStreamId")
        );
    }

    @Test
    void whenGetSendApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> { apisHolder.getSendApi(accessToken)
                        .preloadSendFile("notificationId");
                    return null;
                },
                apisHolder::unload);
    }

    @Test
    void whenGetSendNotificationApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getSendNotificationApi(accessToken)
                        .getSendNotification("notificationId"),
                apisHolder::unload);
    }

    @Test
    void whenGetSendStreamsApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getSendStreamsApi(accessToken)
                        .getStream("sendStreamId"),
                apisHolder::unload);
    }

    @Test
    void whenGetCampaignApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getCampaignApi(accessToken)
                        .fetchAllCampaignIds(),
                apisHolder::unload
        );
    }

    @Test
    void whenGetPaymentsApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getPaymentsApi(accessToken)
                        .notifyPayment(1L, "nav"),
                apisHolder::unload
        );
    }
}
