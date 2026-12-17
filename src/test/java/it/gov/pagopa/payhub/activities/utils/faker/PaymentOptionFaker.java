package it.gov.pagopa.payhub.activities.utils.faker;

import it.gov.pagopa.payhub.activities.utils.TestUtils;
import it.gov.pagopa.pu.debtpositions.dto.generated.PaymentOptionDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.PaymentOptionStatus;
import it.gov.pagopa.pu.debtpositions.dto.generated.PaymentOptionType;

import java.util.List;

import static it.gov.pagopa.payhub.activities.utils.faker.InstallmentFaker.buildInstallmentDTO;
import static it.gov.pagopa.payhub.activities.utils.faker.InstallmentFaker.buildInstallmentDTO2;

public class PaymentOptionFaker {

    public static PaymentOptionDTO buildPaymentOptionDTO(){
        return TestUtils.getPodamFactory().manufacturePojo(PaymentOptionDTO.class)
                .debtPositionId(1L)
                .paymentOptionId(1L)
                .totalAmountCents(100L)
                .paymentOptionIndex(1)
                .status(PaymentOptionStatus.PAID)
                .installments(List.of(buildInstallmentDTO()))
                .description("description")
                .paymentOptionType(PaymentOptionType.SINGLE_INSTALLMENT);
    }

    public static PaymentOptionDTO buildPaymentOptionDTO2(){
        return TestUtils.getPodamFactory().manufacturePojo(PaymentOptionDTO.class)
                .debtPositionId(1L)
                .paymentOptionId(2L)
                .totalAmountCents(100L)
                .paymentOptionIndex(2)
                .status(PaymentOptionStatus.UNPAID)
                .installments(List.of(buildInstallmentDTO(), buildInstallmentDTO2()))
                .description("description")
                .paymentOptionType(PaymentOptionType.SINGLE_INSTALLMENT);
    }

}
