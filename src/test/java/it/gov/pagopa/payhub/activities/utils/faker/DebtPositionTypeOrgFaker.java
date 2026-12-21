package it.gov.pagopa.payhub.activities.utils.faker;

import it.gov.pagopa.payhub.activities.utils.TestUtils;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionTypeOrg;

public class DebtPositionTypeOrgFaker {
    public static DebtPositionTypeOrg buildDebtPositionTypeOrgDTO() {
        return TestUtils.getPodamFactory().manufacturePojo(DebtPositionTypeOrg.class);
    }
}
