package it.gov.pagopa.payhub.activities.utils.faker;

import it.gov.pagopa.payhub.activities.dto.ingestion.debtposition.InstallmentIngestionFlowFileDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.Action;
import it.gov.pagopa.pu.debtpositions.dto.generated.PersonEntityType;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;

import java.math.BigDecimal;

import static it.gov.pagopa.payhub.activities.utils.TestUtils.LOCALDATE;

public class InstallmentIngestionFlowFileDTOFaker {

    public static InstallmentIngestionFlowFileDTO buildInstallmentIngestionFlowFileDTO() {
        return InstallmentIngestionFlowFileDTO.builder()
                .action(Action.I)
                .draft(false)
                .iupdOrg("iupdOrg")
                .iupdPagopa("iupdPagopa")
                .description("description")
                .validityDate(LOCALDATE)
                .multiDebtor(false)
                .notificationDate(LOCALDATE)
                .paymentOptionIndex(1)
                .paymentOptionType("paymentOptionType")
                .paymentOptionDescription("paymentOptionDescription")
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
                .amount(BigDecimal.valueOf(1L))
                .debtPositionTypeCode("debtPositionTypeCode")
                .remittanceInformation("remittanceInformation")
                .legacyPaymentMetadata("legacyPaymentMetadata")
                .flagPuPagoPaPayment(false)
                .generateNotice(true)
                .balance("balance")
                .flagMultiBeneficiary(true)
                .numberBeneficiary(5)
                .transfer1(buildTransferData(1))
                .transfer2(buildTransferData(2))
                .transfer3(buildTransferData(3))
                .transfer4(buildTransferData(4))
                .transfer5(buildTransferData(5))
                .executionConfig("{\"executionConfig\":\"test\"}")
                .build();
    }

    public static InstallmentIngestionFlowFileDTO buildTransferFake() {
        InstallmentIngestionFlowFileDTO installmentIngestionFlowFileDTO = new TransferFake();
        installmentIngestionFlowFileDTO.setAction(Action.I);
        installmentIngestionFlowFileDTO.setDescription("description");
        installmentIngestionFlowFileDTO.setAmount(BigDecimal.valueOf(1L));
        installmentIngestionFlowFileDTO.setDebtPositionTypeCode("typeCode");
        installmentIngestionFlowFileDTO.setEntityType(PersonEntityType.F);
        installmentIngestionFlowFileDTO.setIupdOrg("iupdOrg");
        installmentIngestionFlowFileDTO.setIupdPagopa("iupdPagopa");
        installmentIngestionFlowFileDTO.setRemittanceInformation("info");
        installmentIngestionFlowFileDTO.setPaymentOptionIndex(1);
        installmentIngestionFlowFileDTO.setPaymentOptionType("type");
        installmentIngestionFlowFileDTO.setIud("iud");
        installmentIngestionFlowFileDTO.setFiscalCode("fiscalCode");
        installmentIngestionFlowFileDTO.setLegacyPaymentMetadata("legacy");
        installmentIngestionFlowFileDTO.setFullName("name");
        installmentIngestionFlowFileDTO.setNumberBeneficiary(2);
        installmentIngestionFlowFileDTO.setFlagMultiBeneficiary(true);
        installmentIngestionFlowFileDTO.setFlagPuPagoPaPayment(true);
        installmentIngestionFlowFileDTO.setGenerateNotice(true);
        installmentIngestionFlowFileDTO.setTransfer2(buildTransferData(2));
        return installmentIngestionFlowFileDTO;
    }

    private static MultiValuedMap<String, String> buildTransferData(int index) {
        MultiValuedMap<String, String> transferData = new ArrayListValuedHashMap<>();

        transferData.put("codiceFiscaleEnte_" + index, "codiceFiscaleEnte");
        transferData.put("denominazioneEnte_" + index, "denominazioneEnte");
        transferData.put("ibanAccreditoEnte_" + index, "ibanAccreditoEnte");
        transferData.put("causaleVersamentoEnte_" + index, "causaleVersamentoEnte");
        transferData.put("importoVersamentoEnte_" + index, BigDecimal.valueOf(1).toString());
        transferData.put("codiceTassonomiaEnte_" + index, "codiceTassonomiaEnte");

        return transferData;
    }

    static class TransferFake extends InstallmentIngestionFlowFileDTO {
        @Override
        public MultiValuedMap<String, String> getTransfer2() {
            MultiValuedMap<String, String> fakeTransfer2 = new ArrayListValuedHashMap<>();

            fakeTransfer2.put("codiceFiscaleEnte_2", "codiceFiscaleEnte");
            fakeTransfer2.put("denominazioneEnte_2", "denominazioneEnte");
            fakeTransfer2.put("ibanAccreditoEnte_2", "ibanAccreditoEnte");
            fakeTransfer2.put("importoVersamentoEnte_2", Long.toString(1L));
            fakeTransfer2.put("codiceTassonomiaEnte_2", "codiceTassonomiaEnte");

            return fakeTransfer2;
        }
    }
}
