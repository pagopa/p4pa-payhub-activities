package it.gov.pagopa.payhub.activities.connector.debtposition.client;

import it.gov.pagopa.payhub.activities.connector.debtposition.config.DebtPositionApisHolder;
import it.gov.pagopa.payhub.activities.connector.workflowhub.dto.WfExecutionParameters;
import it.gov.pagopa.payhub.activities.dto.debtposition.DebtPositionIdViewFilters;
import it.gov.pagopa.payhub.activities.exception.common.RestInvokeNotFoundException;
import it.gov.pagopa.payhub.activities.utils.PageUtils;
import it.gov.pagopa.pu.debtpositions.dto.generated.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Lazy
@Slf4j
@Service
public class DebtPositionClient {

    private final DebtPositionApisHolder debtPositionApisHolder;

    public DebtPositionClient(DebtPositionApisHolder debtPositionApisHolder) {
        this.debtPositionApisHolder = debtPositionApisHolder;
    }

    public DebtPositionDTO finalizeSyncStatus(String accessToken, Long debtPositionId, SyncStatusUpdateRequestDTO requestDTO){
        return debtPositionApisHolder.getDebtPositionApi(accessToken).finalizeSyncStatus(debtPositionId, requestDTO);
    }

    public DebtPositionDTO checkAndUpdateInstallmentExpiration(String accessToken, Long debtPositionId){
        return debtPositionApisHolder.getDebtPositionApi(accessToken).checkAndUpdateInstallmentExpiration(debtPositionId);
    }

    public String installmentSynchronize(String accessToken, DebtPositionOrigin origin, InstallmentSynchronizeDTO installmentSynchronizeDTO, WfExecutionParameters wfExecutionParameters, String operatorUserId) {
        ResponseEntity<Void> response = debtPositionApisHolder.getDebtPositionApi(accessToken, operatorUserId)
            .installmentSynchronizeWithHttpInfo(origin, installmentSynchronizeDTO, wfExecutionParameters.isMassive(), wfExecutionParameters.isPartialChange());

        return response.getHeaders().getFirst("x-workflow-id");
    }

    public PagedDebtPositions getDebtPositionsByIngestionFlowFileId(String accessToken, Long ingestionFlowFileId, List<InstallmentStatus> statusToExclude, Integer page, Integer size, List<String> sort){
        return debtPositionApisHolder.getDebtPositionApi(accessToken).getDebtPositionsByIngestionFlowFileId(ingestionFlowFileId, statusToExclude, page, size, sort);
    }

    public String updateInstallmentNotificationDate(String accessToken, UpdateInstallmentNotificationDateRequest updateInstallmentNotificationDateRequest) {
        ResponseEntity<Void> response = debtPositionApisHolder.getDebtPositionApi(accessToken)
            .updateInstallmentNotificationDateWithHttpInfo(updateInstallmentNotificationDateRequest);

        return response.getHeaders().getFirst("x-workflow-id");
    }

    public DebtPositionDTO getDebtPosition(String accessToken, Long debtPositionId) {
        try {
            return debtPositionApisHolder.getDebtPositionApi(accessToken).getDebtPosition(debtPositionId);
        } catch (RestInvokeNotFoundException e) {
            log.info("Cannot find DebtPosition having id: {}", debtPositionId);
            return null;
        }
    }

    public DebtPosition getDebtPositionByInstallmentId(String accessToken, Long installmentId) {
        try {
            return debtPositionApisHolder.getDebtPositionSearchControllerApi(accessToken)
                .crudDebtPositionsFindByInstallmentId(installmentId);
        } catch (RestInvokeNotFoundException e) {
            log.info("Cannot find DebtPosition having installmentId: {}", installmentId);
            return null;
        }
    }

    public void updateTransferIbansAndSyncDebtPosition(
            Long debtPositionId,
            UpdateTransferIbansAndSyncDebtPositionRequestDTO updateTransferIbansAndSyncDebtPositionRequestDTO,
            String accessToken
    ) {
        debtPositionApisHolder.getDebtPositionApi(accessToken)
                .updateTransferIbansAndSyncDebtPosition(debtPositionId, updateTransferIbansAndSyncDebtPositionRequestDTO);
    }

    public PagedModelDebtPositionIdView getDebtPositionsIdView(
            DebtPositionIdViewFilters debtPositionIdViewFilters,
            Pageable pageable,
            String accessToken
    ) {
        return debtPositionApisHolder.getDebtPositionIdViewSearchControllerApi(accessToken)
                .crudDebtPositionIdViewGetDebtPositionIdsByIbansAndDptoId(
                        debtPositionIdViewFilters.getOrganizationId(),
                        debtPositionIdViewFilters.getIban(),
                        debtPositionIdViewFilters.getSyncError(),
                        debtPositionIdViewFilters.getInstallmentStatuses(),
                        debtPositionIdViewFilters.getPostalIban(),
                        debtPositionIdViewFilters.getDptoId(),
                        PageUtils.getPageNumber(pageable),
                        PageUtils.getPageSize(pageable),
                        PageUtils.getSortList(pageable)
                );
    }
}
