package it.gov.pagopa.payhub.activities.connector.workflowhub.client;

import it.gov.pagopa.payhub.activities.connector.workflowhub.config.WorkflowHubApisHolder;
import it.gov.pagopa.payhub.activities.connector.workflowhub.dto.WfExecutionParameters;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.workflowhub.client.generated.DebtPositionApi;
import it.gov.pagopa.pu.workflowhub.dto.generated.PaymentEventType;
import it.gov.pagopa.pu.workflowhub.dto.generated.SyncDebtPositionRequestDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static it.gov.pagopa.payhub.activities.utils.faker.DebtPositionFaker.buildDebtPositionDTO;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowDebtPositionClientTest {

    @Mock
    private WorkflowHubApisHolder workflowHubApisHolderMock;
    @Mock
    private DebtPositionApi debtPositionApiMock;

    private WorkflowDebtPositionClient client;

    @BeforeEach
    void setUp() {
        client = new WorkflowDebtPositionClient(workflowHubApisHolderMock);
    }

    @AfterEach
    void verifyNoMoreInteractions(){
        Mockito.verifyNoMoreInteractions(
                workflowHubApisHolderMock
        );
    }

    @Test
    void whenSyncDebtPositionThenInvokeWithAccessToken(){
        // Given
        String accessToken = "ACCESSTOKEN";
        DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
        SyncDebtPositionRequestDTO syncDebtPositionRequestDTO = new SyncDebtPositionRequestDTO(debtPositionDTO, null);
        WfExecutionParameters wfExecutionParameters = WfExecutionParameters.builder()
                .massive(true)
                .partialChange(false)
                .build();
        PaymentEventType paymentEventType = PaymentEventType.DP_CREATED;
        String eventDescription = "EVENTDESCRIPTION";

        when(workflowHubApisHolderMock.getDebtPositionApi(accessToken))
                .thenReturn(debtPositionApiMock);

        // When
        client.syncDebtPosition(debtPositionDTO, wfExecutionParameters, paymentEventType, eventDescription, accessToken);

        // Then
        verify(debtPositionApiMock)
                .syncDebtPosition(syncDebtPositionRequestDTO, true, false, paymentEventType, eventDescription);
    }
}
