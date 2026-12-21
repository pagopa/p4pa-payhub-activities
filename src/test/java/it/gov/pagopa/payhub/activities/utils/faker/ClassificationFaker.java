package it.gov.pagopa.payhub.activities.utils.faker;

import it.gov.pagopa.payhub.activities.utils.TestUtils;
import it.gov.pagopa.pu.classification.dto.generated.Classification;

public class ClassificationFaker {

    public static Classification buildClassificationDTO() {
        return TestUtils.getPodamFactory().manufacturePojo(Classification.class);
    }

}