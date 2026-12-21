package it.gov.pagopa.payhub.activities.connector.pagopapayments.config;

import it.gov.pagopa.payhub.activities.config.json.JsonConfig;
import it.gov.pagopa.payhub.activities.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.pagopapayments.dto.generated.NoticeRequestMassiveDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;

import static it.gov.pagopa.payhub.activities.utils.faker.DebtPositionFaker.buildDebtPositionDTO;
@ExtendWith(MockitoExtension.class)
class PagoPaPaymentsApisHolderTest extends BaseApiHolderTest {

	private PagoPaPaymentsApisHolder apisHolder;
	private PagoPaPaymentsApiClientConfig apiClientConfig;

	@BeforeEach
	void init() {
		apiClientConfig = PagoPaPaymentsApiClientConfig.builder()
				.baseUrl("http://example.com")
				.maxAttempts(3)
				.printBodyWhenError(true)
				.build();
		apisHolder = new PagoPaPaymentsApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

		verifyApplicationNameConfiguration(apisHolder.getAcaApi(null));
	}

	@Test
	void testRetryConfiguration() {
		assertRetry(apiClientConfig,
				accessToken -> apisHolder.getPrintPaymentNoticeApi(accessToken)
						.generateMassive(new NoticeRequestMassiveDTO())
		);
	}

	@Test
	void whenCreateAcaApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
		assertAuthenticationShouldBeSetInThreadSafeMode(
			accessToken -> {
				apisHolder.getAcaApi(accessToken)
					.syncAca("IUD", buildDebtPositionDTO(), Boolean.FALSE);
				return null;
			},
			apisHolder::unload);
	}

	@Test
	void whenGetPaymentsReportingApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
		assertAuthenticationShouldBeSetInThreadSafeMode(
			accessToken -> apisHolder.getPaymentsReportingApi(accessToken)
					.getPaymentsReportingList(1L, OffsetDateTime.now()),
			apisHolder::unload);
	}

	@Test
	void whenSyncGpdApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
		assertAuthenticationShouldBeSetInThreadSafeMode(
				accessToken -> {
					apisHolder.getGpdApi(accessToken)
							.syncGpd("IUD", buildDebtPositionDTO());
					return null;
				},
				apisHolder::unload);
	}

	@Test
	void whenGenerateMassiveApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
		assertAuthenticationShouldBeSetInThreadSafeMode(
				accessToken ->
					apisHolder.getPrintPaymentNoticeApi(accessToken)
							.generateMassive(new NoticeRequestMassiveDTO()),
				apisHolder::unload);
	}
}