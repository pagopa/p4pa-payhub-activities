package it.gov.pagopa.payhub.activities.utils.faker;

import it.gov.pagopa.payhub.activities.utils.TestUtils;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionOrigin;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionStatus;

import java.util.List;

import static it.gov.pagopa.payhub.activities.utils.faker.PaymentOptionFaker.buildPaymentOptionDTO;
import static it.gov.pagopa.payhub.activities.utils.faker.PaymentOptionFaker.buildPaymentOptionDTO2;

public class DebtPositionFaker {

    public static DebtPositionDTO buildDebtPositionDTO(){
        return TestUtils.getPodamFactory().manufacturePojo(DebtPositionDTO.class)
                .status(DebtPositionStatus.PAID)
                .debtPositionOrigin(DebtPositionOrigin.ORDINARY)
                .flagPuPagoPaPayment(true)
                .debtPositionTypeOrgId(1L)
                .paymentOptions(List.of(buildPaymentOptionDTO()));
    }

    public static DebtPositionDTO buildDebtPositionDTOWithMultiplePO(){
        return TestUtils.getPodamFactory().manufacturePojo(DebtPositionDTO.class)
                .paymentOptions(List.of(buildPaymentOptionDTO(), buildPaymentOptionDTO2()));
    }

}
