package es.ahorra.app.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import es.ahorra.app.R

/**
 * Canales oficiales de GOMV. REGLA: Instagram es el ÚNICO canal social oficial. No se añaden otras redes, ni correos,
 * teléfonos o canales de soporte que no existan. Un único punto de verdad para el enlace.
 */
object OfficialChannels {
    const val INSTAGRAM_URL = "https://www.instagram.com/gomv.agency?bqrl=MW4wbG9vcmJxeWFuYQ=="
    const val INSTAGRAM_HANDLE = "@gomv.agency"
}

/** Abre el perfil oficial: la app de Instagram si está instalada (enlace de aplicación) o, si no, el navegador. */
@Composable
fun OfficialInstagramCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    val cd = stringResource(R.string.official_instagram_cd)
    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.official_instagram_title), style = MaterialTheme.typography.titleMedium)
            Text(OfficialChannels.INSTAGRAM_HANDLE, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.official_instagram_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(
                onClick = {
                    failed = !openExternal(context, OfficialChannels.INSTAGRAM_URL)
                },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = cd },
            ) { Text(stringResource(R.string.official_instagram_open)) }
            if (failed) Text(stringResource(R.string.official_link_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

internal fun openExternal(context: android.content.Context, url: String): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}
