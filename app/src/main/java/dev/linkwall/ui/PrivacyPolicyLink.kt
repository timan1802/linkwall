package dev.linkwall.ui

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import dev.linkwall.R

private const val TAG = "PrivacyPolicyLink"
private const val PRIVACY_POLICY_URL = "https://hellotoday.uk/linkwall/privacy"

/** Google Play 는 앱 안에서도 처리방침을 볼 수 있어야 한다고 정한다. */
@Composable
fun PrivacyPolicyLink() {
    val uriHandler = LocalUriHandler.current
    TextButton(
        onClick = {
            try {
                uriHandler.openUri(PRIVACY_POLICY_URL)
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "처리방침을 열 브라우저가 없음", e)
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.privacy_policy), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
