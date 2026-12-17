package it.gov.pagopa.payhub.activities.utils.faker;

import it.gov.pagopa.pu.debtpositions.dto.generated.Action;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentSynchronizeDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.PersonEntityType;
import it.gov.pagopa.pu.debtpositions.dto.generated.TransferSynchronizeDTO;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.List;

import static it.gov.pagopa.payhub.activities.utils.TestUtils.LOCALDATE;
import static it.gov.pagopa.payhub.activities.utils.TestUtils.OFFSETDATETIMEENDOFTHEDAY;

public class InstallmentSynchronizeDTOFaker {

    public static InstallmentSynchronizeDTO buildInstallmentSynchronizeDTO() {
        return InstallmentSynchronizeDTO.builder()
                .organizationId(1L)
                .ingestionFlowFileId(1L)
                .ingestionFlowFileName("fileName.zip")
                .ingestionFlowFileLineNumber(1L)
                .action(Action.I)
                .draft(false)
                .iupdOrg("iupdOrg")
                .iupdPagopa("iupdPagopa")
                .description("description")
                .validityDate(LOCALDATE)
                .multiDebtor(false)
                .notificationDate(OFFSETDATETIMEENDOFTHEDAY)
                .paymentOptionIndex(1)
                .paymentOptionDescription("paymentOptionDescription")
                .paymentOptionType("paymentOptionType")
                .iud("iud")
                .iuv("iuv")
                .entityType(PersonEntityType.F)
                .fiscalCode("fiscalCode")
                .fullName("fullName")
                .address("address")
                .civic("civic")
                .postalCode("postalCode")
                .location("location")
                .province("province")
                .nation("nation")
                .email("email")
                .dueDate(LOCALDATE)
                .amountCents(100L)
                .debtPositionTypeCode("debtPositionTypeCode")
                .remittanceInformation("remittanceInformation")
                .legacyPaymentMetadata("legacyPaymentMetadata")
                .flagPuPagoPaPayment(false)
                .generateNotice(true)
                .balance("balance")
                .flagMultibeneficiary(true)
                .numberBeneficiary(5)
                .additionalTransfers(List.of(
                        buildTransferSynchronizeDTO(1),
                        buildTransferSynchronizeDTO(2),
                        buildTransferSynchronizeDTO(3),
                        buildTransferSynchronizeDTO(4),
                        buildTransferSynchronizeDTO(5)
                ))
                .executionConfig(JsonNodeFactory.instance.objectNode().put("executionConfig", "test"))
                .ingestionFlowFileName("fileName.zip")
                .build();
    }

    public static TransferSynchronizeDTO buildTransferSynchronizeDTO(int index) {
        return TransferSynchronizeDTO.builder()
                .orgFiscalCode("codiceFiscaleEnte_" + index)
                .orgName("denominazioneEnte_" + index)
                .iban("ibanAccreditoEnte_" + index)
                .remittanceInformation("causaleVersamentoEnte_" + index)
                .amountCents(100L)
                .category("codiceTassonomiaEnte_" + index)
                .transferIndex(index)
                .build();
    }
}
