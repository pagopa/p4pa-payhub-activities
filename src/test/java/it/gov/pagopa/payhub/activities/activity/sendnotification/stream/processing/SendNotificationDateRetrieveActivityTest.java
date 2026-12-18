package it.gov.pagopa.payhub.activities.activity.sendnotification.stream.processing;

import it.gov.pagopa.payhub.activities.connector.debtposition.DebtPositionService;
import it.gov.pagopa.payhub.activities.connector.sendnotification.SendService;
import it.gov.pagopa.payhub.activities.exception.common.RestInvokeNotFoundException;
import it.gov.pagopa.payhub.activities.exception.sendnotification.SendStreamSkippedEventException;
import it.gov.pagopa.pu.debtpositions.dto.generated.UpdateInstallmentNotificationDateRequest;
import it.gov.pagopa.pu.sendnotification.dto.generated.SendNotificationDTO;
import it.gov.pagopa.pu.sendnotification.dto.generated.SendNotificationPaymentsDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.List;

import static it.gov.pagopa.payhub.activities.util.TestUtils.OFFSETDATETIME;
import static it.gov.pagopa.payhub.activities.util.faker.SendNotificationFaker.buildSendNotificationDTO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SendNotificationDateRetrieveActivityTest {

    @Mock
    private SendService sendServiceMock;
    @Mock
    private DebtPositionService debtPositionServiceMock;

    private SendNotificationDateRetrieveActivityImpl sendNotificationDateRetrieve;

    @BeforeEach
    void init() {
        sendNotificationDateRetrieve = new SendNotificationDateRetrieveActivityImpl(sendServiceMock, debtPositionServiceMock);
    }

    @AfterEach
    void verifyNoMoreInteractions() {
        Mockito.verifyNoMoreInteractions(
                sendServiceMock,
                debtPositionServiceMock
        );
    }

    @Test
    void givenAllPaymentsWithNotificationDateWhenRetrieveNotificationDateThenOk() {
        // Given
        String sendNotificationId = "sendNotificationId";
        String notificationRequestId = "notificationRequestId";
        SendNotificationDTO dto = buildSendNotificationDTO(sendNotificationId);

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId)).thenReturn(dto);
        when(sendServiceMock.retrieveNotificationDate(sendNotificationId)).thenReturn(dto);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertEquals(dto, result);
        verify(sendServiceMock).retrieveNotificationDate(sendNotificationId);
        verify(debtPositionServiceMock).updateInstallmentNotificationDate(Mockito.any());
    }

    @Test
    void givenAllPaymentsWithoutNotificationDateWhenRetrieveNotificationDateThenReturnNull() {
        // Given
        String notificationRequestId = "notificationRequestId";
        String sendNotificationId = "sendNotificationId";
        SendNotificationDTO dto = buildSendNotificationDTO(sendNotificationId);
        dto.getPayments().getFirst().setNotificationDate(null);

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId)).thenReturn(dto);
        when(sendServiceMock.retrieveNotificationDate(sendNotificationId)).thenReturn(dto);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertNull(result);
        Mockito.verifyNoInteractions(debtPositionServiceMock);
    }

    @Test
    void givenMixedPaymentsWithAndWithoutNotificationDateWhenRetrieveNotificationDateThenReturnNullAndPartialUpdate() {
        // Given
        String notificationRequestId = "notificationRequestId";
        String sendNotificationId = "sendNotificationId";
        SendNotificationDTO dto = new SendNotificationDTO();
        dto.sendNotificationId(sendNotificationId);

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId)).thenReturn(dto);

        SendNotificationPaymentsDTO paymentWithDate = new SendNotificationPaymentsDTO();
        paymentWithDate.setDebtPositionId(123L);
        paymentWithDate.setNavList(List.of("nav1"));
        paymentWithDate.setNotificationDate(OFFSETDATETIME);

        SendNotificationPaymentsDTO paymentWithoutDate = new SendNotificationPaymentsDTO();
        paymentWithoutDate.setDebtPositionId(456L);
        paymentWithoutDate.setNavList(List.of("nav2"));
        paymentWithoutDate.setNotificationDate(null);

        UpdateInstallmentNotificationDateRequest updateRequest = UpdateInstallmentNotificationDateRequest.builder()
                .debtPositionId(123L)
                .nav(Collections.singletonList("nav1"))
                .notificationDate(OFFSETDATETIME)
                .build();

        dto.setPayments(List.of(paymentWithDate, paymentWithoutDate));

        when(sendServiceMock.retrieveNotificationDate(sendNotificationId)).thenReturn(dto);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertNull(result);
        verify(debtPositionServiceMock).updateInstallmentNotificationDate(updateRequest);
    }

    @Test
    void givenNoPaymentsWhenRetrieveNotificationDateThenReturnDTO() {
        // Given
        String notificationRequestId = "notificationRequestId";
        String sendNotificationId = "sendNotificationId";
        SendNotificationDTO dto = new SendNotificationDTO();
        dto.setSendNotificationId(sendNotificationId);
        dto.setPayments(Collections.emptyList());

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId)).thenReturn(dto);
        when(sendServiceMock.retrieveNotificationDate(sendNotificationId)).thenReturn(dto);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertEquals(dto, result);
        Mockito.verifyNoInteractions(debtPositionServiceMock);
    }

    @Test
    void givenNoNotificationWhenRetrieveNotificationDateThenReturnNull() {
        // Given
        String notificationRequestId = "notificationRequestId";

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId))
                .thenReturn(null);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertNull(result);
        verify(sendServiceMock, times(0)).retrieveNotificationDate(notificationRequestId);
        Mockito.verifyNoInteractions(debtPositionServiceMock);
    }

    @Test
    void givenNotFoundNotificationWhenRetrieveNotificationDateThenThrowSendNotificationNotFoundException() {
        // Given
        String notificationRequestId = "notificationRequestId";

        doThrow(new RestInvokeNotFoundException("APPNAME", HttpStatus.NOT_FOUND, "ERROR", "ERRORCODE", "ERRORMESSAGE", "BODY"))
                .when(sendServiceMock)
                .retrieveNotificationByNotificationRequestId(notificationRequestId);

        // When
        SendStreamSkippedEventException sendStreamSkippedEventException = Assertions.assertThrows(
                SendStreamSkippedEventException.class,
                () -> sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId)
        );

        // Then
        assertNotNull(sendStreamSkippedEventException);
        String causeErrorMessage = "Notification for notificationRequestId %s not found: error message ERRORMESSAGE".formatted(notificationRequestId);
        assertEquals(
            "Skipped an error during execution of activity %s: %s".formatted(SendNotificationDateRetrieveActivity.class.getSimpleName(), causeErrorMessage),
            sendStreamSkippedEventException.getMessage()
        );
        verify(sendServiceMock, times(0)).retrieveNotificationDate(notificationRequestId);
        Mockito.verifyNoInteractions(debtPositionServiceMock);
    }

    @Test
    void givenPagoPaPaymentWithNotificationDateAndF24PaymentWhenRetrieveNotificationDateThenReturnDTO() {
        // Given
        String notificationRequestId = "notificationRequestId";
        String sendNotificationId = "sendNotificationId";
        SendNotificationDTO dto = new SendNotificationDTO();
        dto.setSendNotificationId(sendNotificationId);

        SendNotificationPaymentsDTO pagoPaPayment = new SendNotificationPaymentsDTO();
        pagoPaPayment.setDebtPositionId(123L);
        pagoPaPayment.setNavList(List.of("nav1"));
        pagoPaPayment.setNotificationDate(OFFSETDATETIME);

        SendNotificationPaymentsDTO f24Payment = new SendNotificationPaymentsDTO();
        f24Payment.setNavList(Collections.emptyList());

        dto.setPayments(List.of(pagoPaPayment, f24Payment));

        UpdateInstallmentNotificationDateRequest updateRequest = UpdateInstallmentNotificationDateRequest.builder()
                .debtPositionId(pagoPaPayment.getDebtPositionId())
                .nav(pagoPaPayment.getNavList())
                .notificationDate(pagoPaPayment.getNotificationDate())
                .build();

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId)).thenReturn(dto);
        when(sendServiceMock.retrieveNotificationDate(sendNotificationId)).thenReturn(dto);
        doNothing().when(debtPositionServiceMock).updateInstallmentNotificationDate(updateRequest);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertSame(dto, result);
    }

    @Test
    void givenOnlyF24PaymentsWhenRetrieveNotificationDateThenReturnDTO() {
        // Given
        String notificationRequestId = "notificationRequestId";
        String sendNotificationId = "sendNotificationId";
        SendNotificationDTO dto = new SendNotificationDTO();
        dto.setSendNotificationId(sendNotificationId);

        SendNotificationPaymentsDTO f24PaymentWithEmptyNavList = new SendNotificationPaymentsDTO();
        f24PaymentWithEmptyNavList.setNavList(Collections.emptyList());

        SendNotificationPaymentsDTO f24PaymentWithNullNavList = new SendNotificationPaymentsDTO();

        dto.setPayments(List.of(f24PaymentWithEmptyNavList, f24PaymentWithNullNavList));

        when(sendServiceMock.retrieveNotificationByNotificationRequestId(notificationRequestId)).thenReturn(dto);
        when(sendServiceMock.retrieveNotificationDate(sendNotificationId)).thenReturn(dto);

        // When
        SendNotificationDTO result = sendNotificationDateRetrieve.sendNotificationDateRetrieve(notificationRequestId);

        // Then
        assertSame(dto, result);
    }
}
