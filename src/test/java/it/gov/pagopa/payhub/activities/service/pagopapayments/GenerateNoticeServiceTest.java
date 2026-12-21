package it.gov.pagopa.payhub.activities.service.pagopapayments;

import it.gov.pagopa.payhub.activities.connector.pagopapayments.PrintPaymentNoticeService;
import it.gov.pagopa.pu.debtpositions.dto.generated.*;
import it.gov.pagopa.pu.pagopapayments.dto.generated.GeneratedNoticeMassiveFolderDTO;
import it.gov.pagopa.pu.pagopapayments.dto.generated.NoticeRequestMassiveDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static it.gov.pagopa.payhub.activities.utils.faker.DebtPositionFaker.buildDebtPositionDTO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenerateNoticeServiceTest {

    @Mock
    private PrintPaymentNoticeService printPaymentNoticeServiceMock;

    private GenerateNoticeService generateNoticeService;

    @BeforeEach
    void setUp() {
        generateNoticeService = new GenerateNoticeService(printPaymentNoticeServiceMock);
    }

    @AfterEach
    void verifyNoMoreInteractions(){
        Mockito.verifyNoMoreInteractions(printPaymentNoticeServiceMock);
    }

    @Test
    void whenGenerateNoticesThenOk() {
        Long ingestionFlowFileId = 1L;
        String folderId = "folderId";
        DebtPositionDTO debtPosition1 = buildDebtPositionDTO();
        DebtPositionDTO debtPosition2 = buildDebtPositionDTO();
        debtPosition2.getPaymentOptions().getFirst().getInstallments().getFirst().setStatus(InstallmentStatus.UNPAID);

        List<DebtPositionDTO> debtPositionsGenerateNotices = List.of(debtPosition1, debtPosition2);
        List<String> navListGenerateNotices = List.of("nav", "nav2");
        long pdfGenerated = 2;

        String requestId = "PU_" + debtPosition1.getOrganizationId() + "_" + ingestionFlowFileId + "_1";

        NoticeRequestMassiveDTO requestMassive = NoticeRequestMassiveDTO.builder()
            .debtPositions(debtPositionsGenerateNotices)
            .navList(navListGenerateNotices)
            .requestId(requestId)
            .build();
        GeneratedNoticeMassiveFolderDTO responseFolder = GeneratedNoticeMassiveFolderDTO.builder()
            .folderId(folderId)
            .build();

        when(printPaymentNoticeServiceMock.generateMassive(requestMassive))
            .thenReturn(responseFolder);

        String result = generateNoticeService.generateNotices(ingestionFlowFileId, debtPositionsGenerateNotices, navListGenerateNotices, 1);

        assertEquals(folderId, result);
        assertEquals(2, pdfGenerated);
    }
}
