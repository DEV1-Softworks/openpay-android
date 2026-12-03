package mx.dev1.openpay.sdk.ui.components

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import mx.dev1.openpay.sdk.i18n.OpenpayLanguage
import mx.dev1.openpay.sdk.i18n.OpenpayLocale
import mx.dev1.openpay.sdk.ui.theme.OpenpayTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OpenpaySecurePaymentBadgeComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        OpenpayLocale.override = null
    }

    private fun renderBadge(useDarkTheme: Boolean = false) {
        composeRule.setContent {
            OpenpayTheme(useDarkTheme = useDarkTheme) {
                OpenpaySecurePaymentBadge()
            }
        }
    }

    @Test
    fun `badge shows the caption and the logo in the light theme`() {
        renderBadge()

        composeRule.onNodeWithText("Payments securely processed by Openpay").assertIsDisplayed()
        composeRule.onNodeWithTag(OpenpayFormTags.SECURE_PAYMENT_LOGO, useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun `badge shows the caption and the logo in the dark theme`() {
        renderBadge(useDarkTheme = true)

        composeRule.onNodeWithText("Payments securely processed by Openpay").assertIsDisplayed()
        composeRule.onNodeWithTag(OpenpayFormTags.SECURE_PAYMENT_LOGO, useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun `caption and logo are announced as a single element`() {
        renderBadge()

        composeRule.onNodeWithTag(OpenpayFormTags.SECURE_PAYMENT_BADGE)
            .assertTextEquals("Payments securely processed by Openpay")
            .assertContentDescriptionEquals("Openpay by BBVA")
    }

    @Test
    fun `caption follows the language override`() {
        OpenpayLocale.override = OpenpayLanguage.SPANISH

        renderBadge()

        composeRule.onNodeWithText("Pagos procesados de forma segura por Openpay").assertIsDisplayed()
    }
}
