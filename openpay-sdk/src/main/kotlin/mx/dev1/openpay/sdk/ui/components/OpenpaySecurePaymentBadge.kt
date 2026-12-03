package mx.dev1.openpay.sdk.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.dev1.openpay.sdk.R
import mx.dev1.openpay.sdk.i18n.OpenpayLocalized

private const val DARK_SURFACE_MAXIMUM_LUMINANCE = 0.5f

/**
 * Picks the Openpay logo that matches the surface it is drawn on: the dark
 * artwork over dark surfaces and the light artwork over light ones.
 */
@DrawableRes
internal fun openpayLogoDrawableResId(surfaceColor: Color): Int =
    if (surfaceColor.luminance() < DARK_SURFACE_MAXIMUM_LUMINANCE) {
        R.drawable.openpaydark
    } else {
        R.drawable.openpaylight
    }

/**
 * "Payments securely processed by Openpay" caption with the Openpay logo
 * below it. Openpay policy requires it wherever card data is captured:
 * [OpenpayCardForm] already renders it after the submit button, so only
 * layouts built from the individual fields need to add it.
 *
 * The logo follows the dark mode of the theme in use: it is chosen from the
 * surface color of the current MaterialTheme, so it stays right when the
 * host app forces a light or dark theme regardless of the system setting.
 *
 * Accessibility: the caption and the logo are announced together as a
 * single element, and the caption follows the user's font scale.
 */
@Composable
fun OpenpaySecurePaymentBadge(modifier: Modifier = Modifier) = OpenpayLocalized {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(OpenpayFormTags.SECURE_PAYMENT_BADGE)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.openpay_secure_payment_caption),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
        Image(
            painter = painterResource(openpayLogoDrawableResId(MaterialTheme.colorScheme.surface)),
            contentDescription = stringResource(R.string.openpay_logo_description),
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .testTag(OpenpayFormTags.SECURE_PAYMENT_LOGO),
        )
    }
}
