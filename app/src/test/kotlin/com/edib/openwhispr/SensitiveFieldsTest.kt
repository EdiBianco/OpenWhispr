package com.edib.openwhispr

import android.text.InputType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveFieldsTest {
    @Test fun `password variations are sensitive`() {
        val text = InputType.TYPE_CLASS_TEXT
        assertTrue(SensitiveFields.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_PASSWORD))
        assertTrue(SensitiveFields.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
        assertTrue(SensitiveFields.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
        assertTrue(SensitiveFields.isPasswordInputType(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD))
    }

    @Test fun `ordinary fields are not sensitive`() {
        val text = InputType.TYPE_CLASS_TEXT
        assertFalse(SensitiveFields.isPasswordInputType(text))
        assertFalse(SensitiveFields.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
        assertFalse(SensitiveFields.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_URI))
        assertFalse(SensitiveFields.isPasswordInputType(text or InputType.TYPE_TEXT_FLAG_MULTI_LINE))
        assertFalse(SensitiveFields.isPasswordInputType(InputType.TYPE_CLASS_NUMBER))
        // TYPE_NUMBER_VARIATION_PASSWORD shares its bits with TYPE_TEXT_VARIATION_URI.
        assertFalse(SensitiveFields.isPasswordInputType(InputType.TYPE_CLASS_PHONE or InputType.TYPE_NUMBER_VARIATION_PASSWORD))
    }

    @Test fun `banking apps are matched by package`() {
        assertTrue(SensitiveFields.isBankingApp("com.truist.mobile"))
        assertTrue(SensitiveFields.isBankingApp("com.fidelity.android"))
        assertTrue(SensitiveFields.isBankingApp("com.chase.sig.android"))
        assertFalse(SensitiveFields.isBankingApp("com.whatsapp"))
        assertFalse(SensitiveFields.isBankingApp(null))
    }
}
