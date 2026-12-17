package it.gov.pagopa.payhub.activities.activity.debtposition.synchronize.gpd;

import it.gov.pagopa.payhub.activities.connector.pagopapayments.GpdService;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static it.gov.pagopa.payhub.activities.utils.faker.DebtPositionFaker.buildDebtPositionDTO;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SynchronizeInstallmentGpdActivityTest {

    @Mock
    private GpdService gpdServiceMock;

    private SynchronizeInstallmentGpdActivity activity;

    @BeforeEach
    void init() {
        activity = new SynchronizeInstallmentGpdActivityImpl(gpdServiceMock);
    }

    @Test
    void testSynchronizeInstallmentAcaActivity(){
        String iud = "IUD";
        String iupdPagoPa = "IUPDPAGOPA";
        DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();

        when(gpdServiceMock.syncInstallmentGpd(iud, debtPositionDTO))
                .thenReturn(iupdPagoPa);

        String result = activity.synchronizeInstallmentGpd(debtPositionDTO, iud);

        Assertions.assertSame(iupdPagoPa, result);
    }
}
