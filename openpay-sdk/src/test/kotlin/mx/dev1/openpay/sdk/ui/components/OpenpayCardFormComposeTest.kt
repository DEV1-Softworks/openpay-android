package mx.dev1.openpay.sdk.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import mx.dev1.openpay.sdk.domain.model.Card
import mx.dev1.openpay.sdk.ui.theme.OpenpayTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OpenpayCardFormComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var validatedCard: Card? = null

    private fun renderForm() {
        composeRule.setContent {
            OpenpayTheme {
                OpenpayCardForm(onCardValidated = { card -> validatedCard = card })
            }
        }
    }

    private fun fillValidCard() {
        composeRule.onNodeWithTag(OpenpayFormTags.HOLDER_NAME_FIELD)
            .performTextInput("Juan Pérez Ramírez")
        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("4111111111111111")
        composeRule.onNodeWithTag(OpenpayFormTags.EXPIRATION_FIELD)
            .performTextInput("1230")
        composeRule.onNodeWithTag(OpenpayFormTags.SECURITY_CODE_FIELD)
            .performTextInput("110")
    }

    @Test
    fun `submitting a valid card delivers it to the callback`() {
        renderForm()
        fillValidCard()

        composeRule.onNodeWithTag(OpenpayFormTags.SUBMIT_BUTTON).performClick()

        val card = checkNotNull(validatedCard)
        assertEquals("4111111111111111", card.cardNumber)
        assertEquals(12, card.expirationMonth)
        assertEquals(30, card.expirationYear)
        assertEquals("110", card.securityCode)
    }

    @Test
    fun `submitting an empty form shows errors and keeps the callback silent`() {
        renderForm()

        composeRule.onNodeWithTag(OpenpayFormTags.SUBMIT_BUTTON).performClick()

        assertNull(validatedCard)
        composeRule.onNodeWithText("Enter a valid card number").assertIsDisplayed()
        composeRule.onNodeWithText("Enter the name as printed on the card").assertIsDisplayed()
    }

    @Test
    fun `typing a visa number shows the brand logo on the preview`() {
        renderForm()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("4111")

        composeRule.onNodeWithTag(
            OpenpayFormTags.CARD_PREVIEW_BRAND_LOGO,
            useUnmergedTree = true,
        ).assertExists()
    }

    @Test
    fun `card number shows formatted groups while typing`() {
        renderForm()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("41111111")

        composeRule.onNodeWithText("4111 1111").assertIsDisplayed()
    }

    @Test
    fun `card number stops accepting digits after the sixteenth`() {
        renderForm()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("4111111111111111999")

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .assertTextContains("4111 1111 1111 1111")
    }

    @Test
    fun `american express card number stops accepting digits after the fifteenth`() {
        renderForm()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("378282246310005999")

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .assertTextContains("3782 822463 10005")
    }

    @Test
    fun `american express security code accepts four digits`() {
        renderForm()
        fillValidCard()
        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextReplacement("378282246310005")
        composeRule.onNodeWithTag(OpenpayFormTags.SECURITY_CODE_FIELD)
            .performTextReplacement("12345")

        composeRule.onNodeWithTag(OpenpayFormTags.SUBMIT_BUTTON).performClick()

        assertEquals("1234", checkNotNull(validatedCard).securityCode)
    }

    @Test
    fun `security code shrinks to three digits when the card stops being american express`() {
        renderForm()
        fillValidCard()
        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextReplacement("378282246310005")
        composeRule.onNodeWithTag(OpenpayFormTags.SECURITY_CODE_FIELD)
            .performTextReplacement("1234")
        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextReplacement("4111111111111111")

        composeRule.onNodeWithTag(OpenpayFormTags.SUBMIT_BUTTON).performClick()

        assertEquals("123", checkNotNull(validatedCard).securityCode)
    }

    @Test
    fun `secure payment badge is shown after the submit button`() {
        renderForm()

        val submitButtonBounds = composeRule.onNodeWithTag(OpenpayFormTags.SUBMIT_BUTTON)
            .getUnclippedBoundsInRoot()
        val badgeBounds = composeRule.onNodeWithTag(OpenpayFormTags.SECURE_PAYMENT_BADGE)
            .getUnclippedBoundsInRoot()

        composeRule.onNodeWithText("Payments securely processed by Openpay").assertExists()
        composeRule.onNodeWithTag(OpenpayFormTags.SECURE_PAYMENT_LOGO, useUnmergedTree = true)
            .assertExists()
        assertTrue(badgeBounds.top >= submitButtonBounds.bottom)
    }

    @Test
    fun `card preview is shown by default and mirrors the typed number`() {
        renderForm()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_PREVIEW).assertIsDisplayed()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("41111111")

        composeRule.onNodeWithText("4111 1111 •••• ••••", useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `card preview can be disabled by the host app`() {
        composeRule.setContent {
            OpenpayTheme {
                OpenpayCardForm(
                    onCardValidated = { card -> validatedCard = card },
                    showCardPreview = false,
                )
            }
        }

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_PREVIEW).assertDoesNotExist()
    }

    @Test
    fun `fixing a field after a failed submit clears its error`() {
        renderForm()
        composeRule.onNodeWithTag(OpenpayFormTags.SUBMIT_BUTTON).performClick()
        composeRule.onNodeWithText("Enter a valid card number").assertIsDisplayed()

        composeRule.onNodeWithTag(OpenpayFormTags.CARD_NUMBER_FIELD)
            .performTextInput("4111111111111111")

        composeRule.onNodeWithText("Enter a valid card number").assertDoesNotExist()
        assertNotNull(composeRule)
    }
}
