package com.sbro.emucorex.core

import org.junit.Assert.assertFalse
import org.junit.Test

class ProBillingGateTest {
    @Test
    fun billingIsDisabledUntilNexusProductsAreVerified() {
        assertFalse(PLAY_BILLING_ENABLED)
    }
}
