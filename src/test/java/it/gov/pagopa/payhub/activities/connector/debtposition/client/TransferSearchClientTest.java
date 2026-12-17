package it.gov.pagopa.payhub.activities.connector.debtposition.client;

import it.gov.pagopa.payhub.activities.connector.debtposition.config.DebtPositionApisHolder;
import it.gov.pagopa.payhub.activities.exception.common.RestInvokeNotFoundException;
import it.gov.pagopa.payhub.activities.utils.faker.TransferFaker;
import it.gov.pagopa.pu.debtpositions.client.generated.TransferSearchControllerApi;
import it.gov.pagopa.pu.debtpositions.dto.generated.CollectionModelTransfer;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentStatus;
import it.gov.pagopa.pu.debtpositions.dto.generated.Transfer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferSearchClientTest {
	@Mock
	DebtPositionApisHolder debtPositionApisHolderMock;
	@Mock
	private TransferSearchControllerApi transferSearchControllerApiMock;

	private TransferSearchClient transferSearchClient;

	@BeforeEach
	void setUp() { transferSearchClient = new TransferSearchClient(debtPositionApisHolderMock);	}

	@AfterEach
	void tearDown() { verifyNoMoreInteractions(debtPositionApisHolderMock); }

	@Test
	void whenFindBySemanticKeyThenInvokeWithAccessToken() {
		// Given
		String accessToken = "ACCESSTOKEN";
		Long organizationId = 0L;
		String iuv = "IUV";
		String iur = "IUR";
		Integer transferIndex = 1;
		Transfer expectedResult = TransferFaker.buildTransfer();

		when(debtPositionApisHolderMock.getTransferSearchControllerApi(accessToken)).thenReturn(transferSearchControllerApiMock);
		when(transferSearchControllerApiMock.crudTransfersFindBySemanticKey(
			organizationId,
			iuv,
			iur,
			transferIndex,
			Set.of(InstallmentStatus.PAID, InstallmentStatus.REPORTED)
		)).thenReturn(expectedResult);

		// When
		Transfer result = transferSearchClient.findBySemanticKey(
			organizationId,
			iuv,
			iur,
			transferIndex,
			Set.of(InstallmentStatus.PAID, InstallmentStatus.REPORTED),
			accessToken
		);

		// Then
		assertSame(expectedResult, result);
	}

	@Test
	void givenNotExistentTransferWhenFindBySemanticKeyThenNull() {
		// Given
		String accessToken = "ACCESSTOKEN";
		Long organizationId = 0L;
		String iuv = "IUV";
		String iur = "IUR";
		Integer transferIndex = 1;

		when(debtPositionApisHolderMock.getTransferSearchControllerApi(accessToken)).thenReturn(transferSearchControllerApiMock);
		when(transferSearchControllerApiMock.crudTransfersFindBySemanticKey(
			organizationId,
			iuv,
			iur,
			transferIndex,
			Set.of(InstallmentStatus.PAID, InstallmentStatus.REPORTED)
		)).thenThrow(new RestInvokeNotFoundException("APPNAME", HttpStatus.NOT_FOUND, "ERROR", "ERRORCODE", "ERRORMESSAGE", "BODY"));

		// When
		Transfer result = transferSearchClient.findBySemanticKey(
			organizationId,
			iuv,
			iur,
			transferIndex,
			Set.of(InstallmentStatus.PAID, InstallmentStatus.REPORTED),
			accessToken
		);

		// Then
		Assertions.assertNull(result);
	}

	@Test
	void whenFindByInstallmentIdThenInvokeWithAccessToken() {
		// Given
		String accessToken = "ACCESSTOKEN";
		Long installmentId = 0L;
		CollectionModelTransfer expectedResult = TransferFaker.buildCollectionModelTransfer();

		when(debtPositionApisHolderMock.getTransferSearchControllerApi(accessToken)).thenReturn(transferSearchControllerApiMock);
		when(transferSearchControllerApiMock.crudTransfersFindByInstallmentId(installmentId)
		).thenReturn(expectedResult);

		// When
		CollectionModelTransfer result = transferSearchClient.findByInstallmentId(installmentId,accessToken);

		// Then
		assertSame(expectedResult, result);
	}


}