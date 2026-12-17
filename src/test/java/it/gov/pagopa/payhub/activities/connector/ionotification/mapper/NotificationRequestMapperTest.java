package it.gov.pagopa.payhub.activities.connector.ionotification.mapper;

import it.gov.pagopa.payhub.activities.service.debtposition.ionotification.IoNotificationGenericPlaceholderResolverService;
import it.gov.pagopa.payhub.activities.utils.faker.DebtPositionFaker;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.IONotificationDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentDTO;
import it.gov.pagopa.pu.ionotification.dto.generated.NotificationRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static it.gov.pagopa.payhub.activities.utils.TestUtils.checkNotNullFields;
import static it.gov.pagopa.payhub.activities.utils.faker.IONotificationDTOFaker.buildIONotificationDTO;
import static it.gov.pagopa.payhub.activities.utils.faker.InstallmentFaker.buildInstallmentDTO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationRequestMapperTest {

    @Mock
    private IoNotificationGenericPlaceholderResolverService ioNotificationGenericPlaceholderResolverServiceMock;

    private NotificationRequestMapper mapper;

    @BeforeEach
    void init() {
        mapper = new NotificationRequestMapper(ioNotificationGenericPlaceholderResolverServiceMock);
    }

    @Test
    void givenMapWhenOnlyOnePOAndMultipleInstallmentThenOk() {
        // Given
        DebtPositionDTO debtPosition = DebtPositionFaker.buildDebtPositionDTO();
        debtPosition.getPaymentOptions().getFirst().setInstallments(List.of(buildInstallmentDTO(),buildInstallmentDTO()));
        IONotificationDTO ioNotificationDTO = buildIONotificationDTO();
        String expectedMarkdown = "expectedMarkdown";
        String expectedSubject = "expectedSubject";

        when(ioNotificationGenericPlaceholderResolverServiceMock.applyDefaultPlaceholder(
                ioNotificationDTO.getIoTemplateMessage(),
                debtPosition,
                debtPosition.getPaymentOptions().getFirst().getInstallments().getFirst()
        )).thenReturn(expectedMarkdown);

        when(ioNotificationGenericPlaceholderResolverServiceMock.applyDefaultPlaceholder(
                ioNotificationDTO.getIoTemplateSubject(),
                debtPosition,
                debtPosition.getPaymentOptions().getFirst().getInstallments().getFirst()
        )).thenReturn(expectedSubject);

        // When
        List<NotificationRequestDTO> result = mapper.map(
                debtPosition,
                ioNotificationDTO);

        // Then
        checkNotNullFields(result.getFirst());
        assertEquals(expectedMarkdown, result.getFirst().getMarkdown());
        assertEquals(2, result.size());
    }

    @Test
    void givenMapWhenOnlyOnePOWithInstallmentWithoutDueDateThenOk() {
        // Given
        DebtPositionDTO debtPosition = DebtPositionFaker.buildDebtPositionDTO();
        InstallmentDTO installment1 = buildInstallmentDTO();
        installment1.setDueDate(null);
        InstallmentDTO installment2 = buildInstallmentDTO();
        installment2.setDueDate(null);
        debtPosition.getPaymentOptions().getFirst().setInstallments(List.of(installment1,installment2));
        IONotificationDTO ioNotificationDTO = buildIONotificationDTO();

        String expectedMarkdown = "expectedMarkdown";
        when(ioNotificationGenericPlaceholderResolverServiceMock.applyDefaultPlaceholder(
                ioNotificationDTO.getIoTemplateMessage(),
                debtPosition,
                debtPosition.getPaymentOptions().getFirst().getInstallments().getFirst()
        )).thenReturn(expectedMarkdown);

        String expectedSubject = "expectedSubject";
        when(ioNotificationGenericPlaceholderResolverServiceMock.applyDefaultPlaceholder(
                ioNotificationDTO.getIoTemplateSubject(),
                debtPosition,
                debtPosition.getPaymentOptions().getFirst().getInstallments().getFirst()
        )).thenReturn(expectedSubject);


        // When
        List<NotificationRequestDTO> result = mapper.map(
                debtPosition,
                ioNotificationDTO);

        // Then
        checkNotNullFields(result.getFirst());
        assertEquals(expectedMarkdown, result.getFirst().getMarkdown());

        // size is 1 because dueDate is null for all installments
        assertEquals(1, result.size());
    }

    @Test
    void givenMapWhenMoreThenOnePOThenOk() {
        // Given
        DebtPositionDTO debtPosition = DebtPositionFaker.buildDebtPositionDTOWithMultiplePO();
        IONotificationDTO ioNotificationDTO = buildIONotificationDTO();

        String expectedMarkdown = "expectedMarkdown";
        when(ioNotificationGenericPlaceholderResolverServiceMock.applyDefaultPlaceholder(
                ioNotificationDTO.getIoTemplateMessage(),
                debtPosition,
                debtPosition.getPaymentOptions().getFirst().getInstallments().getFirst()
        )).thenReturn(expectedMarkdown);

        String expectedSubject = "expectedSubject";
        when(ioNotificationGenericPlaceholderResolverServiceMock.applyDefaultPlaceholder(
                ioNotificationDTO.getIoTemplateSubject(),
                debtPosition,
                debtPosition.getPaymentOptions().getFirst().getInstallments().getFirst()
        )).thenReturn(expectedSubject);

        // When
        List<NotificationRequestDTO> result = mapper.map(
                debtPosition,
                ioNotificationDTO);

        // Then
        checkNotNullFields(result.getFirst(), "nav", "orgFiscalCode");
        assertEquals(expectedMarkdown, result.getFirst().getMarkdown());
        // size is 1 because fiscalCode is the same for all installments
        assertEquals(1, result.size());
    }
}
