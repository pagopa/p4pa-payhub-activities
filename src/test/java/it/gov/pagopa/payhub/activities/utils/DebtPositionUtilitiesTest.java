package it.gov.pagopa.payhub.activities.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DebtPositionUtilitiesTest {

	@Test
	void iuv2navShouldPrependAuxDigit() {
		String iuv = "12345";
		String result = DebtPositionUtilities.iuv2nav(iuv, "3");
		assertEquals("312345", result);
	}
}