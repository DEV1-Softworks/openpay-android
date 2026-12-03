package mx.dev1.openpay.sdk.ui.components

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import mx.dev1.openpay.sdk.R
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenpaySecurePaymentBadgeTest {

    @Test
    fun `light surfaces use the light logo`() {
        assertEquals(R.drawable.openpaylight, openpayLogoDrawableResId(Color.White))
        assertEquals(R.drawable.openpaylight, openpayLogoDrawableResId(lightColorScheme().surface))
    }

    @Test
    fun `dark surfaces use the dark logo`() {
        assertEquals(R.drawable.openpaydark, openpayLogoDrawableResId(Color.Black))
        assertEquals(R.drawable.openpaydark, openpayLogoDrawableResId(darkColorScheme().surface))
    }
}
