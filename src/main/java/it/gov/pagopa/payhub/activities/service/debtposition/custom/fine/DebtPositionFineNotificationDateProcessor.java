package it.gov.pagopa.payhub.activities.service.debtposition.custom.fine;

import it.gov.pagopa.payhub.activities.connector.debtposition.InstallmentService;
import it.gov.pagopa.payhub.activities.dto.debtposition.HandleFineDebtPositionResult;
import it.gov.pagopa.payhub.activities.dto.debtposition.syncwfconfig.FineWfExecutionConfig;
import it.gov.pagopa.payhub.activities.utils.Constants;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.PaymentOptionType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Objects;

import static it.gov.pagopa.payhub.activities.utils.Utilities.toOffsetDateTimeEndOfTheDay;

@Lazy
@Slf4j
@Service
public class DebtPositionFineNotificationDateProcessor {

    private final InstallmentService installmentService;

    public DebtPositionFineNotificationDateProcessor(InstallmentService installmentService) {
        this.installmentService = installmentService;
    }

    public HandleFineDebtPositionResult processNotificationDate(DebtPositionDTO debtPositionDTO, FineWfExecutionConfig executionParams) {
        HandleFineDebtPositionResult response = new HandleFineDebtPositionResult();

        boolean notified = processPaymentOptions(debtPositionDTO, executionParams, response);

        response.setNotified(notified);
        response.setDebtPositionDTO(debtPositionDTO);
        return response;
    }

    private boolean processPaymentOptions(DebtPositionDTO debtPositionDTO, FineWfExecutionConfig executionParams, HandleFineDebtPositionResult response) {
        boolean[] notified = {false};

        debtPositionDTO.getPaymentOptions().forEach(po -> po.getInstallments().stream()
                .filter(installment -> installment.getNotificationDate() != null)
                .forEach(installment -> {
                    boolean processed = false;
                    if (PaymentOptionType.REDUCED_SINGLE_INSTALLMENT.equals(po.getPaymentOptionType())) {
                        processed = processNotifiedReducedSingleInstallment(executionParams, installment, response);
                    } else if (PaymentOptionType.SINGLE_INSTALLMENT.equals(po.getPaymentOptionType())) {
                        processed = processNotifiedSingleInstallment(executionParams, installment);
                    }

                    notified[0] |= processed;
                }));

        return notified[0];
    }

    private boolean processNotifiedReducedSingleInstallment(FineWfExecutionConfig executionParams, InstallmentDTO installment, HandleFineDebtPositionResult response) {
        boolean notified = processDueDate(installment, executionParams.getDiscountDays());
        response.setReductionEndDate(toOffsetDateTimeEndOfTheDay(installment.getDueDate()));
        return notified;
    }

    private boolean processNotifiedSingleInstallment(FineWfExecutionConfig executionParams, InstallmentDTO installment) {
        return processDueDate(installment, executionParams.getExpirationDays());
    }

    private boolean processDueDate(InstallmentDTO installment, long days2add) {
        LocalDate nextDueDate = Objects.requireNonNull(installment.getNotificationDate()).plusDays(days2add).atZoneSameInstant(Constants.ZONEID).toLocalDate();
        if (!nextDueDate.equals(installment.getDueDate())) {
            installment.setDueDate(ObjectUtils.max(nextDueDate, LocalDate.now(Constants.ZONEID)));

            log.info("Updating installment with id: {} to new dueDate: {} ", installment.getInstallmentId(), installment.getDueDate());
            installmentService.updateDueDate(installment.getInstallmentId(), installment.getDueDate());
            return true;
        }

        return false;
    }
}
